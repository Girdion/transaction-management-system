package com.example.transactions.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.isIn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"debug=false", "spring.main.banner-mode=off"})
@AutoConfigureMockMvc
class TransactionApiTest {
    private static final String HEADER = "Transaction Date,Account Number,Account Holder Name,Amount,Status\n";
    private static final String VALID = """
            {"transactionDate":"2025-03-11","accountNumber":"0042","accountHolderName":"Alex Rivera","amount":"125.5"}
            """;

    @TempDir static Path directory;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @DynamicPropertySource
    static void csvPath(DynamicPropertyRegistry registry) {
        registry.add("app.transactions.csv-path", () -> directory.resolve("transactions.csv").toString());
    }

    @BeforeEach
    void resetCsv() throws Exception {
        Files.writeString(directory.resolve("transactions.csv"), HEADER);
    }

    @Test
    void getsEmptyArrayThenCreatesAndReadsTheSameTransaction() throws Exception {
        mvc.perform(get("/transactions")).andExpect(status().isOk()).andExpect(content().json("[]", JsonCompareMode.STRICT));

        String created = mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("0042"))
                .andExpect(jsonPath("$.amount").value("125.50"))
                .andExpect(jsonPath("$.status", isIn(new String[]{"Pending", "Settled", "Failed"})))
                .andReturn().getResponse().getContentAsString();

        var rows = mapper.createArrayNode().add(mapper.readTree(created));
        mvc.perform(get("/transactions")).andExpect(status().isOk()).andExpect(content().json(rows.toString(), JsonCompareMode.STRICT));
    }

    @Test
    void rejectsUnsupportedMediaAndInvalidJsonShape() throws Exception {
        mvc.perform(post("/transactions").contentType(MediaType.TEXT_PLAIN).content(VALID))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));

        for (String invalid : new String[]{"{", "[]", VALID.replace("\"125.5\"", "125.5"),
                VALID.replace("\"amount\"", "\"status\"")}) {
            mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(invalid))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        }
    }

    @Test
    void reportsFieldErrorsAndStorageFailures() throws Exception {
        mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.accountNumber").exists());
        mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("2025-03-11", "2025-02-30").replace("125.5", "0.001")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.transactionDate").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").exists());

        Files.writeString(directory.resolve("transactions.csv"), "malformed");
        mvc.perform(get("/transactions")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("STORAGE_ERROR"))
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }
}

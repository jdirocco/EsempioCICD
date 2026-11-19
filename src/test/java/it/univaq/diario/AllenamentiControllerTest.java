package it.univaq.diario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AllenamentiControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void registraERecuperaUnaSessione() throws Exception {
        mvc.perform(post("/allenamenti")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tipo":"corsa","durataMinuti":30}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber());

        mvc.perform(get("/allenamenti"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].tipo").value("corsa"))
            .andExpect(jsonPath("$[0].durataMinuti").value(30));
    }

    @Test
    void rifiutaUnaDurataZero() throws Exception {
        mvc.perform(post("/allenamenti")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tipo":"corsa","durataMinuti":0}
                    """))
            .andExpect(status().isBadRequest());
    }
}

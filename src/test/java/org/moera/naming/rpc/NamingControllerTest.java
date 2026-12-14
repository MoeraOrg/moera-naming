package org.moera.naming.rpc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.moera.naming.Config;
import org.moera.naming.registry.Registry;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NamingController.class)
@Import({Config.class, NamingService.class})
class NamingControllerTest {

    @Inject
    private MockMvc mvc;

    @MockitoBean
    private Registry registry;

    @Test
    void acceptsPositionalParameters() throws Exception {
        mvc.perform(post("/moera-naming")
                        .contentType("application/json-rpc")
                        .accept("application/json-rpc")
                        .content("""
                                {"jsonrpc":"2.0","method":"isFree","params":["alice",1],"id":42}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json-rpc"))
                .andExpect(jsonPath("$.jsonrpc").value("2.0"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.result").value(true));
        verify(registry).get("alice", 1);
    }

    @Test
    void acceptsNamedParameters() throws Exception {
        mvc.perform(post("/moera-naming")
                        .contentType("application/json")
                        .content("""
                                {"jsonrpc":"2.0","method":"isFree","params":{"generation":2,"name":"bob"},"id":"abc"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc"))
                .andExpect(jsonPath("$.result").value(true));
        verify(registry).get("bob", 2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "[]", "[{},1]", "[\"alice\",null]"})
    void rejectsInvalidParameters(String params) throws Exception {
        mvc.perform(post("/moera-naming")
                        .contentType("application/json")
                        .content("""
                                {"jsonrpc":"2.0","method":"isFree","params":%s,"id":7}
                                """.formatted(params)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.error.code").value(-32602));
    }

    @Test
    void includesRequestIdInError() throws Exception {
        mvc.perform(post("/moera-naming")
                        .contentType("application/json-rpc")
                        .content("""
                                {"jsonrpc":"2.0","method":"unknown","params":[],"id":3}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.error.code").value(-32601));
    }

}

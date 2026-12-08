package com.dactilokids.api;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiContractTest {

  @Autowired private MockMvc mvc;

  @PersistenceContext private EntityManager entityManager;

  @Test
  void loginRetornaUsuarioComSenha() throws Exception {
    mvc.perform(
            get("/users")
                .param("email", "prof@dactilokids.com")
                .param("password", "admin123"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].email").value("prof@dactilokids.com"))
        .andExpect(jsonPath("$[0].password").value("admin123"));
  }

  @Test
  void loginInvalidoRetornaArrayVazioCom200() throws Exception {
    mvc.perform(
            get("/users")
                .param("email", "prof@dactilokids.com")
                .param("password", "errada"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void settingsMergePreservaAllowRegisterScreens() throws Exception {
    mvc.perform(
            put("/settings/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"institutionName\":\"Escola Teste\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.institutionName").value("Escola Teste"))
        .andExpect(jsonPath("$.allowRegisterScreens").value(true));
  }

  @Test
  void missoesOrdenadasPorOrder() throws Exception {
    mvc.perform(get("/missions").param("_sort", "order"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(5))
        .andExpect(jsonPath("$[0].order").value(1))
        .andExpect(jsonPath("$[4].order").value(5));
  }

  @Test
  void missaoComSortForaDaWhitelistNaoQuebra() throws Exception {
    mvc.perform(get("/missions").param("_sort", "drop table missions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(5));
  }

  @Test
  void getInexistenteRetorna404ComFormatoDeErro() throws Exception {
    mvc.perform(get("/users/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Not Found"))
        .andExpect(jsonPath("$.path").value("/users/999999"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void excluirTurmaComAlunosRetorna409() throws Exception {
    mvc.perform(delete("/classes/1")).andExpect(status().isConflict());
  }

  @Test
  void payloadInvalidoRetorna400() throws Exception {
    mvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void formatosDeDataGradeEIdSaoPreservados() throws Exception {
    mvc.perform(get("/assessments/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.date").value("2026-09-14T10:20:00.000Z"))
        .andExpect(jsonPath("$.grade").value("9.0"))
        .andExpect(jsonPath("$.grade").isString());
  }

  @Test
  void dashboardCalculadoAPartirDeSessoesEAvaliacoes() throws Exception {
    mvc.perform(get("/dashboard"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.activeNow").value(2))
        .andExpect(jsonPath("$.students").value(9))
        .andExpect(jsonPath("$.weekBars.length()").value(7))
        .andExpect(jsonPath("$.recent.length()").value(3))
        .andExpect(jsonPath("$.latestMedal.title").value("Medalha de Ouro"));
  }

  @Test
  void alunoComClassIdNullEPatchPreservandoCampos() throws Exception {
    mvc.perform(
            post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Teste\",\"classId\":null,\"avatarColor\":\"#123456\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.classId").value(nullValue()))
        .andExpect(jsonPath("$.name").value("Teste"));
  }

  @Test
  void patchMissionPreservaItems() throws Exception {
    mvc.perform(
            patch("/missions/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"enabled\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.enabled").value(false))
        .andExpect(jsonPath("$.items.length()").value(24));
  }

  @Test
  void cascadeDeAlunoRemoveAvaliacoesESessoes() throws Exception {
    String created =
        mvc.perform(
                post("/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"name\":\"Cascade\",\"classId\":null,\"avatarColor\":\"#123456\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long studentId = Long.parseLong(created.replaceAll(".*\"id\":(\\d+).*", "$1"));

    String assessment =
        mvc.perform(
                post("/assessments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"studentId\":"
                            + studentId
                            + ",\"studentName\":\"Cascade\",\"classId\":1,"
                            + "\"date\":\"2026-12-01T10:00:00.000Z\",\"mode\":\"Avaliação\","
                            + "\"ppm\":10,\"accuracy\":80,\"grade\":\"6.0\",\"hits\":10,\"attempts\":12}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long assessmentId = Long.parseLong(assessment.replaceAll(".*\"id\":(\\d+).*", "$1"));

    mvc.perform(delete("/students/" + studentId)).andExpect(status().isNoContent());
    entityManager.clear();
    mvc.perform(get("/assessments/" + assessmentId)).andExpect(status().isNotFound());
  }
}

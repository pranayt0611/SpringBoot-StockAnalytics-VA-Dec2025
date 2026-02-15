package io.endeavour.stocks.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.endeavour.stocks.entity.crud.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class CrudControllerTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(CrudControllerTest.class);

    @Autowired
    MockMvc mockMvc;

    ObjectMapper objectMapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();

    ThreadLocal<Person> personThreadLocal = new ThreadLocal<>();

    @Test
    public void getPerson_NotFound() throws Exception {
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/crud/getPerson?personID=2018");
        mockMvc.perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void getPerson_Exist() throws Exception {
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/crud/getPerson?personID=2018");
        MvcResult mvcResult = mockMvc.perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String contentAsString = mvcResult.getResponse().getContentAsString();
        LOGGER.info("Http Response extracted as a String is {}", contentAsString);

        Person returnedPerson = objectMapper.readValue(contentAsString, Person.class);
        LOGGER.info("Returned Person is {}", returnedPerson);

        assertEquals("Godzilla", returnedPerson.getFirstName());
        assertEquals(1980, returnedPerson.getDob().getYear());
    }

    @Test
    public void insertPerson() throws Exception {
        String inputJSON = readJsonFromFile("data/create-person.json");
        LOGGER.info("JSON to be Inserted Into the Person table is {}", inputJSON);

        Person personBeforeInsertion = objectMapper.readValue(inputJSON, Person.class);

        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/crud/insertPerson")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inputJSON);

        MvcResult mvcResult = mockMvc.perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String contentAsString = mvcResult.getResponse().getContentAsString();

        Person personAfterInsertion = objectMapper.readValue(contentAsString, Person.class);
        LOGGER.info("Returned Person is {}", personAfterInsertion);

        assertTrue(personAfterInsertion.getPersonID() != 0);
        assertEquals(personBeforeInsertion.getFirstName(), personAfterInsertion.getFirstName());
        assertEquals(personBeforeInsertion.getLastName(), personAfterInsertion.getLastName());
        assertEquals(personBeforeInsertion.getDob(), personAfterInsertion.getDob());
    }

    @Nested
    class UpdateDeletePerson {
        @BeforeEach
        public void insertPerson() throws Exception {
            String inputJSON = readJsonFromFile("data/create-person.json");
            LOGGER.info("JSON to be Inserted Into the Person table is {}", inputJSON);

            Person personBeforeInsertion = objectMapper.readValue(inputJSON, Person.class);

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/crud/insertPerson")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(inputJSON);

            MvcResult mvcResult = mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andReturn();

            String contentAsString = mvcResult.getResponse().getContentAsString();

            Person personAfterInsertion = objectMapper.readValue(contentAsString, Person.class);
            LOGGER.info("Returned Person is {}", personAfterInsertion);

            personThreadLocal.set(personAfterInsertion);
        }

        @Test
        public void updatePerson() throws Exception {
            Person orginialInsertedPerson = personThreadLocal.get();
            LOGGER.info("Person before update is {}", orginialInsertedPerson);

            orginialInsertedPerson.setFirstName("Kong");
            orginialInsertedPerson.setLastName("Gigantus");
            orginialInsertedPerson.setDob(LocalDate.parse("1953-01-01", DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put("/crud/updatePerson?personID=" + orginialInsertedPerson.getPersonID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(orginialInsertedPerson));

            MvcResult mvcResult = mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andReturn();

            String contentAsString = mvcResult.getResponse().getContentAsString();

            Person updatedPerson = objectMapper.readValue(contentAsString, Person.class);
            LOGGER.info("Returned Person is {}", updatedPerson);

            assertEquals(orginialInsertedPerson.getFirstName(), updatedPerson.getFirstName());
            assertEquals(orginialInsertedPerson.getLastName(), updatedPerson.getLastName());
            assertEquals(orginialInsertedPerson.getDob(), updatedPerson.getDob());
            personThreadLocal.remove();
        }

        @Test
        public void updatedPerson_PersonIDMismatch() throws Exception {
            Person orginialInsertedPerson = personThreadLocal.get();
            Person person = orginialInsertedPerson;
            LOGGER.info("Person before update is {}", person);

            person.setFirstName("Kong");
            person.setLastName("Gigantus");
            person.setDob(LocalDate.parse("1953-01-01", DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put("/crud/updatePerson?personID=100")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(person));

            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isBadRequest());
            personThreadLocal.remove();
        }

        @Test
        public void deletePerson_HappyPath() throws Exception {
            Person personTobeDeleted = personThreadLocal.get();

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.delete("/crud/deletePerson?personID=" + personTobeDeleted.getPersonID());

            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk());

            personThreadLocal.remove();
        }

        @Test
        public void deletePerson_DoesNotExist() throws Exception {
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.delete("/crud/deletePerson?personID=100");

            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isBadRequest());

            personThreadLocal.remove();
        }
    }

    /**
     * Method to read a file as a String from the given input file Path
     */
    private String readJsonFromFile(String filePath) throws IOException {
        Resource resource = new ClassPathResource(filePath);
        return Files.readString(resource.getFile().toPath());
    }
}
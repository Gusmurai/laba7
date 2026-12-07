package ru.kafpin.testfx.dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.kafpin.testfx.models.Student;
import ru.kafpin.testfx.models.StudentDTO;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class StudentApiDao implements Dao<Student, Long> {

    private static final String BASE_URL = "http://127.0.0.1:8080/v1/students";
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Student findById(Long id) {
        try {
            URL url = new URL(BASE_URL + "/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                System.err.println("Ошибка! Получен код " + conn.getResponseCode());
                return null;
            }

            String content = readResponse(conn);
            return mapper.readValue(content, Student.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Collection<Student> findAll() {
        try {
            URL url = new URL(BASE_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                System.err.println("Ошибка! Получен код " + conn.getResponseCode());
                return new ArrayList<>();
            }

            String content = readResponse(conn);
            return mapper.readValue(content, new TypeReference<List<Student>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Поиск по группе или её части через параметр запроса ?department=...
    public Collection<Student> findByDepartment(String department) {
        try {
            URI uri = new URI(
                    "http",
                    "127.0.0.1:8080",
                    "/v1/students",
                    "department=" + department,
                    null
            );
            URL url = new URL(uri.toASCIIString());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                System.err.println("Ошибка! Получен код " + conn.getResponseCode());
                return new ArrayList<>();
            }

            String content = readResponse(conn);
            return mapper.readValue(content, new TypeReference<List<Student>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Создание студента через StudentDTO (POST /v1/students/dto)
    public Student saveDto(StudentDTO studentDTO) {
        try {
            String json = mapper.writeValueAsString(studentDTO);

            URL url = new URL(BASE_URL + "/dto");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = con.getResponseCode();
            if (code != 200 && code != 201) {
                System.err.println("Ошибка создания! Получен код " + code);
                return null;
            }

            String response = readResponse(con);
            return mapper.readValue(response, Student.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Student save(Student entity) {
        try {
            String json = mapper.writeValueAsString(entity);

            URL url = new URL(BASE_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = con.getResponseCode();
            if (code != 200 && code != 201) {
                System.err.println("Ошибка создания! Получен код " + code);
                return null;
            }

            String response = readResponse(con);
            return mapper.readValue(response, Student.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Student update(Student entity) {
        try {
            String json = mapper.writeValueAsString(entity);

            URL url = new URL(BASE_URL + "/" + entity.getId());
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("PUT");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            if (con.getResponseCode() != 200) {
                System.err.println("Ошибка обновления! Получен код " + con.getResponseCode());
                return null;
            }

            String response = readResponse(con);
            return mapper.readValue(response, Student.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void delete(Student entity) {
        if (entity != null && entity.getId() != null) {
            deleteById(entity.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            URL url = new URL(BASE_URL + "/" + id);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("DELETE");

            int code = con.getResponseCode();
            if (code != 200 && code != 204) {
                System.err.println("Ошибка удаления! Получен код " + code);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Вспомогательный метод для чтения ответа из потока в строку
    private String readResponse(HttpURLConnection conn) throws Exception {
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line);
            }
        }
        return content.toString();
    }
}
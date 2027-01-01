package com.example.javaproject.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@RequestMapping("/api/array")
@RestController
public class ArrayOperations {
//        {
//            "student_list": [
//            {"id": "1", "name": "Alice", "age": 30},
//            {"id": "2", "name": "Bob", "age": 25},
//            {"id": "3", "name": "Charlie", "age": 35}
//     ],
//            "student_id": "1",
//                "class": "10th"
//        }

    @PostMapping("/find-vlaue-byid")
    public ResponseEntity<HashMap<String, Object>> findVlaueById(@RequestBody JsonNode body){
        String studentId = body.path("student_id").asText();
        JsonNode studentList = body.path("student_list");
        HashMap<String, Object> response = new HashMap();
        JsonNode value = new ObjectMapper().createObjectNode();
        int total = 0;
        for (JsonNode student : studentList) {
            if (student.path("id").asText().equals(studentId)) {
                total++;
                value = student;
//              return ResponseEntity.ok(student);
                break;
            }
        }
//        int total = studentList.size();// value.size();
//        if (total > 0) {
//            return ResponseEntity.ok(value);
//        } else {
//            return ResponseEntity.ok(value);<JsonNode>
//            //return ResponseEntity.notFound().build();
//        }
        response.put("student",value);
        response.put("total",total);
        //return ResponseEntity.ok(response);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @PostMapping("/filter-vlaue-byid")
    public ResponseEntity<HashMap<String, Object>> filterVlaueById(@RequestBody JsonNode body){
        String studentId = body.path("student_id").asText();
        JsonNode studentList = body.path("student_list");
        HashMap<String, Object> response = new HashMap();
        ArrayList<JsonNode> list = new ArrayList<>();
        for (JsonNode student : studentList) {
            if (student.path("id").asText().equals(studentId)) {
                list.add(student);
            }
        }

        int total = list.size();
        response.put("student",list);
        response.put("total",total);
        //return ResponseEntity.ok(response);
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(response);
    }


    @PostMapping("/array-filter")
    public ResponseEntity<HashMap<String, Object>> arrayFilter(@RequestBody JsonNode body){
        String studentId = body.path("student_id").asText();
        JsonNode studentList = body.path("student_list");
        HashMap<String, Object> response = new HashMap();
        ArrayList<HashMap<String,Object>> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            int id = i+1;
            HashMap<String, Object> s1 = new HashMap<>();
            s1.put("id", id);
            s1.put("name", "Student" + id);
            s1.put("age", (2 + id));
            list.add(s1);
        }

        List<HashMap<String, Object>> result = list.stream()
                .filter(student -> student.get("id").equals(1))
                .collect(Collectors.toList());
        int total = result.size();

        response.put("student",result);
        response.put("total",total);
        return ResponseEntity.status(200).contentType(MediaType.APPLICATION_JSON).body(response);
    }
}
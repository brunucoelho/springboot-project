package br.com.springboot.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;

public class Student {
    private int id;
    private String name;
    public static List<String> studentList;

    static {
        studenteRepository();
    }


    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public Student(String name) {
        this.name = name;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {

    }
    public Student() {
    }

    private static void studenteRepository() {
        studentList = new ArrayList<>(asList(new Student("Deku"), new Student("Todoroki"), new  Student("Eren")));
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

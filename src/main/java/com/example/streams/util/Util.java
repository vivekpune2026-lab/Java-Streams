package com.example.streams.util;

import com.example.streams.model.Employee;

import java.util.List;
import java.util.stream.Collectors;

public class Util {

    public static void main(String[] args) {
        top5ByAge();
    }


    // select top 5 employees in each department with age > 33
    static void top5ByAge() {
        List<String> emp1 = EmployeeDatabase.EMPLOYEES.stream()
                .map(e -> e.name().toUpperCase())
                        .limit(3).collect(Collectors.toList());


//                .filter(d -> d.age() > 33)
//                .sorted((e1, e2) -> Integer.compare(e2.age(), e1.age()))
//                .limit(5)
//                .collect(Collectors.toList());

        System.out.println("------------");
        emp1.stream().forEach(System.out::println);
    }

    static void filter1(){
        EmployeeDatabase.EMPLOYEES.stream()
                .filter(e -> e.dept().equals("IT"))
                .forEach(System.out::println);

        List<Employee> emp1 = EmployeeDatabase.EMPLOYEES.stream()
                .filter(d -> d.age() > 33)
                .collect(Collectors.toList());

        System.out.println("------------");
        emp1.stream().forEach(System.out::println);
    }
}

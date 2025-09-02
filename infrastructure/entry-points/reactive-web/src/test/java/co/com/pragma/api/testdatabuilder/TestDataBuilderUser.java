package co.com.pragma.api.testdatabuilder;

import co.com.pragma.model.user.User;

import java.math.BigInteger;
import java.time.LocalDate;

public class TestDataBuilderUser {

    private final BigInteger id;
    private final String nombre;
    private final String apellido;
    private final String email;
    private String dni;
    private final Long telefono;
    private final Long salarioBase;
    private final LocalDate fechaNacimiento;
    private final String direccion;

    public TestDataBuilderUser() {
        this.id = BigInteger.valueOf(1L);
        this.nombre = "Alejandro";
        this.apellido = "Isaza";
        this.email = "hola@hellokitty.com";
        this.dni = "c123";
        this.telefono = 2312332324L;
        this.salarioBase = 15000000L;
        this.fechaNacimiento = LocalDate.now();
        this.direccion = "carrera 77 # 90 - 27";
    }

    public TestDataBuilderUser dni(String dni){
        this.dni = dni;
        return this;
    }

    public User build() {
        return new User(id, nombre, apellido, email, dni, telefono, salarioBase, fechaNacimiento, direccion);
    }
}

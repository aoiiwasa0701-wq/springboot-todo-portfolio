package com.example.todo.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "todos")
public class Todo {

    @Id
	@Column(name="id")
	@GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;
	
    @Column(name="todo")
    private String todo;

    @Column(name="register_date")
    private LocalDate registerDate;

    @Column(name="complete_date")
    private LocalDate completeDate;

    @Column(name="complete_flag")
    private boolean completeFlag;
}
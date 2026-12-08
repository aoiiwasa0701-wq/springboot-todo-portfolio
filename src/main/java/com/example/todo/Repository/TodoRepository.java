package com.example.todo.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todo.entity.Todo;

public interface TodoRepository extends JpaRepository<Todo, Integer> {
	
	Page<Todo> findByCompleteFlag(
			boolean completeFlag, Pageable pageable);
}
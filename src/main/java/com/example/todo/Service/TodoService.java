package com.example.todo.Service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.todo.Repository.TodoRepository;
import com.example.todo.entity.Todo;

@Service
public class TodoService {
private TodoRepository todoRepository;
	
	public TodoService(TodoRepository todoRepository) {
		this.todoRepository=todoRepository;
	}
	public Page<Todo> findAll(Pageable pageable) {
		 return todoRepository.findAll(pageable);
	}
	public void save(Todo todo) {
		todoRepository.save(todo);
	}
	
	public Page<Todo> findByCompletion(boolean completed, Pageable pageable) {
        return todoRepository.findByCompleteFlag(completed, pageable);
    }
	
	public void completeTodo(Integer id) {

	    Todo todo = todoRepository.findById(id)
	            .orElseThrow();

	    todo.setCompleteFlag(true);
	    todo.setCompleteDate(LocalDate.now());

	    todoRepository.save(todo);
	}
	

}

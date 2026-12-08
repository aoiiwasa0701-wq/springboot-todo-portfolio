package com.example.todo.controller;

import java.time.LocalDate;
import java.util.Optional;
import com.example.todo.config.RenderDemoAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.todo.Service.TodoService;
import com.example.todo.entity.Todo;


@Controller
public class IndexController {

    private final TodoService todoService;
    private final Optional<RenderDemoAccount> demoAccount;

    public IndexController(TodoService todoService, Optional<RenderDemoAccount> demoAccount) {
        this.todoService=todoService;
        this.demoAccount = demoAccount;
    }

    @GetMapping("/todo/index")
    public String index(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="false") boolean completed, Model model) {

        // データベースから全件取得
        //List
    	 Pageable pageable = PageRequest.of(page, 5, Sort.by("id"));
    	Page<Todo> todoPage = todoService.findByCompletion(completed, pageable);


        // HTMLにデータを渡す
        model.addAttribute("todoPage", todoPage);
        model.addAttribute("completed", completed);
        model.addAttribute("today", LocalDate.now());

        // todos.htmlを表示
        return "todo/index";
    }
    @GetMapping("/login")
    public String login(Model model) {
        demoAccount.ifPresent(account -> model.addAttribute("renderDemo", account));
        return "todo/login";
    }
    @GetMapping("/todo/register")
    public String show() {
    	return "todo/register";
    }
    @PostMapping("/todo/register")
    public String register(@ModelAttribute("todoForm") Todo todo) {
    	todoService.save(todo);
    	return "redirect:/todo/index";
    }
    @PostMapping("/todo/complete/{id}")
    public String completeTodo(@PathVariable Integer id, RedirectAttributes redirectAttributes) {

        todoService.completeTodo(id);
        redirectAttributes.addFlashAttribute("taskCompleted", true);

        return "redirect:/todo/index";
    }
    
}

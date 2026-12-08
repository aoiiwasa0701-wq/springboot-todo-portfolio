package com.example.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import com.example.todo.Repository.TodoRepository;
import com.example.todo.entity.Todo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class TodoWorkflowTest {
    @Autowired MockMvc mvc;
    @Autowired TodoRepository todos;

    @Test
    @WithMockUser
    void linksToTheNextPageOfIncompleteTasks() throws Exception {
        for (int index = 1; index <= 4; index++) {
            Todo task = new Todo();
            task.setTodo("ページ確認用タスク " + index);
            task.setRegisterDate(LocalDate.now());
            todos.save(task);
        }
        mvc.perform(get("/todo/index"))
                .andExpect(content().string(containsString("href=\"/todo/index?page=1&amp;completed=false\"")));
        mvc.perform(get("/todo/index").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ページ確認用タスク 4")));
    }

    @Test
    @WithMockUser
    void registersAndCompletesATask() throws Exception {
        String title = "架空の動作確認タスク";
        LocalDate today = LocalDate.now();
        mvc.perform(get("/todo/index"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("デモ用資料を作成する")))
                .andExpect(content().string(containsString("class=\"tag urgent\">高")))
                .andExpect(content().string(containsString("class=\"tag soon\">中")))
                .andExpect(content().string(not(containsString("練習用タスクを完了する"))));
        mvc.perform(get("/todo/register")).andExpect(status().isOk());
        mvc.perform(post("/todo/register").with(csrf())
                .param("todo", title).param("registerDate", today.toString()))
                .andExpect(redirectedUrl("/todo/index"));
        Todo task = todos.findAll().stream().filter(value -> title.equals(value.getTodo())).findFirst().orElseThrow();
        assertThat(task.getRegisterDate()).isEqualTo(today);
        mvc.perform(get("/todo/index")).andExpect(content().string(containsString(title)));
        mvc.perform(post("/todo/complete/{id}", task.getId())).andExpect(status().isForbidden());
        mvc.perform(post("/todo/complete/{id}", task.getId()).with(csrf()))
                .andExpect(redirectedUrl("/todo/index")).andExpect(flash().attribute("taskCompleted", true));
        assertThat(todos.findById(task.getId()).orElseThrow().isCompleteFlag()).isTrue();
        mvc.perform(get("/todo/index")).andExpect(content().string(not(containsString(title))));
        mvc.perform(get("/todo/index").param("completed", "true"))
                .andExpect(content().string(containsString(title)))
                .andExpect(content().string(containsString("✓ 完了")));
        mvc.perform(get("/todo/index").flashAttr("taskCompleted", true))
                .andExpect(content().string(containsString("petal-burst")));
    }
}

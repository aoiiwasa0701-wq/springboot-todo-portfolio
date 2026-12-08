package com.example.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import javax.sql.DataSource;
import com.example.todo.config.RenderDemoAccount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("render")
class RenderDemoTest {
    @Autowired MockMvc mvc;
    @Autowired RenderDemoAccount account;
    @Autowired DataSource dataSource;

    @Test
    void usesInMemoryH2AndDisplaysAWorkingDemoLogin() throws Exception {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
        }
        mvc.perform(get("/login"))
                .andExpect(content().string(containsString(account.getUsername())))
                .andExpect(content().string(containsString(account.getPassword())));
        mvc.perform(formLogin().user(account.getUsername()).password(account.getPassword()))
                .andExpect(authenticated().withUsername(account.getUsername()));
        mvc.perform(get("/todo/index").with(user(account.getUsername())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("デモ用資料を作成する")));
    }

    @Test
    void allowsLoginLogoutAndReloginInTheSameProcess() throws Exception {
        mvc.perform(formLogin().user(account.getUsername()).password(account.getPassword()))
                .andExpect(authenticated().withUsername(account.getUsername()));
        mvc.perform(logout()).andExpect(status().is3xxRedirection());
        mvc.perform(formLogin().user(account.getUsername()).password(account.getPassword()))
                .andExpect(authenticated().withUsername(account.getUsername()));
    }
}

package com.pharmacy.management;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void apiRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/stocks"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void pharmacistCanReadStocks() throws Exception {
        mvc.perform(get("/api/stocks").with(user("pharmacist").roles("PHARMACIST")))
            .andExpect(status().isOk());
    }

    @Test
    void pharmacistCannotReadAuditLogs() throws Exception {
        mvc.perform(get("/api/audit").with(user("pharmacist").roles("PHARMACIST")))
            .andExpect(status().isForbidden());
    }

    @Test
    void managerCanReadReports() throws Exception {
        mvc.perform(get("/api/reports/summary").with(user("manager").roles("MANAGER")))
            .andExpect(status().isOk());
    }

    @Test
    void pharmacistCannotReadReports() throws Exception {
        mvc.perform(get("/api/reports/summary").with(user("pharmacist").roles("PHARMACIST")))
            .andExpect(status().isForbidden());
    }

    @Test
    void administratorCanReadAuditLogs() throws Exception {
        mvc.perform(get("/api/audit").with(user("admin").roles("ADMINISTRATOR")))
            .andExpect(status().isOk());
    }

    @Test
    void pharmacistCannotManageSuppliers() throws Exception {
        mvc.perform(get("/supplier").with(user("pharmacist").roles("PHARMACIST")))
            .andExpect(status().isForbidden());
    }

    @Test
    void logoutUsesSpringSecurity() throws Exception {
        mvc.perform(post("/logout").with(user("admin").roles("ADMINISTRATOR")).with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void stockPagesUseSharedNavbarAndStockActiveItem() throws Exception {
        mvc.perform(get("/stock").with(user("pharmacist").roles("PHARMACIST")))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("navbar-custom")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/stock\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("active")));
    }

    @Test
    void managerCanOpenAllPrimaryPages() throws Exception {
        String[] pages = {"/supplier/home", "/stock", "/supplier", "/invoice", "/expert", "/info"};
        for (String page : pages) {
            mvc.perform(get(page).with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        }
    }

    @Test
    void legacyRoutesRedirectToCanonicalEndpoints() throws Exception {
        mvc.perform(get("/stock/login"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
        mvc.perform(get("/supplier/info").with(user("manager").roles("MANAGER")))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/info"));
        mvc.perform(get("/supplier/AskExpert").with(user("manager").roles("MANAGER")))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/expert"));
        mvc.perform(get("/supplier/invoice").with(user("manager").roles("MANAGER")))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/invoice"));
    }
}

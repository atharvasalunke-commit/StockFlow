package com.stockflow.integration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.stockflow.entity.Product;
import com.stockflow.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

class CatalogTest extends AbstractIntegrationTest {
    @Autowired
    ProductRepository productRepository;

    TestUser owner;
    TestUser staff;
    TestUser outsider;
    long orgId;
    String orgUrl;
    long unitId;

    @BeforeEach
    void setUp() throws Exception {
        owner = newUser();
        staff = newUser();
        outsider = newUser();

        orgId = createOrganization(owner, "Fresh Mart");
        orgUrl = "/api/organizations/" + orgId;
        addMember(owner, orgId, staff, "STAFF");

        String units = get("/api/units", owner).andReturn().getResponse().getContentAsString();
        unitId = ((Number) JsonPath.read(units, "$[0].id")).longValue();
    }

    String productJson(String sku) {
        return """
                {"sku": "%s", "name": "Basmati Rice", "unitId": %d, "price": 450.00}
                """.formatted(sku, unitId);
    }

    String productJsonWithCategory(String sku, long categoryId) {
        return """
                {"sku": "%s", "name": "Basmati Rice", "categoryId": %d, "unitId": %d, "price": 450.00}
                """.formatted(sku, categoryId, unitId);
    }

    String categoryJson(String name) {
        return """
                {"name": "%s"}
                """.formatted(name);
    }

    long createProduct(TestUser user, String organizationUrl, String sku) throws Exception {
        String response = post(organizationUrl + "/products", user, productJson(sku))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    long createCategory(TestUser user, String organizationUrl, String name) throws Exception {
        String response = post(organizationUrl + "/categories", user, categoryJson(name))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void outsiderGets404OnCatalogEndpoints() throws Exception {
        get(orgUrl + "/products", outsider).andExpect(status().isNotFound());
        post(orgUrl + "/products", outsider, productJson("RICE-1")).andExpect(status().isNotFound());
        get(orgUrl + "/categories", outsider).andExpect(status().isNotFound());
        post(orgUrl + "/categories", outsider, categoryJson("Grains")).andExpect(status().isNotFound());
    }

    @Test
    void productOfAnotherOrganizationGets404() throws Exception {
        long otherOrgId = createOrganization(outsider, "Other Shop");
        long otherProductId = createProduct(outsider, "/api/organizations/" + otherOrgId, "RICE-1");
        String url = orgUrl + "/products/" + otherProductId;
        String updateBody = """
                {"name": "Hacked", "unitId": %d, "price": 1.00}
                """.formatted(unitId);

        get(url, owner).andExpect(status().isNotFound());
        put(url, owner, updateBody).andExpect(status().isNotFound());
    }

    @Test
    void skuIsUniquePerOrganization() throws Exception {
        long otherOrgId = createOrganization(outsider, "Other Shop");
        String otherOrgUrl = "/api/organizations/" + otherOrgId;

        post(orgUrl + "/products", owner, productJson("RICE-1")).andExpect(status().isCreated());
        post(orgUrl + "/products", owner, productJson("RICE-1")).andExpect(status().isConflict());
        post(otherOrgUrl + "/products", outsider, productJson("RICE-1")).andExpect(status().isCreated());
    }

    @Test
    void productCannotUseACategoryOfAnotherOrganization() throws Exception {
        long otherOrgId = createOrganization(outsider, "Other Shop");
        long otherCategoryId = createCategory(outsider, "/api/organizations/" + otherOrgId, "Grains");

        post(orgUrl + "/products", owner, productJsonWithCategory("RICE-1", otherCategoryId))
                .andExpect(status().isNotFound());

        Product sneaky = new Product(orgId, "RICE-2", "Rice", otherCategoryId, unitId, new BigDecimal("10.00"));
        assertThatThrownBy(() -> productRepository.saveAndFlush(sneaky))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_products_category");
    }

    @Test
    void staffCanListProductsButGets403CreatingOne() throws Exception {
        get(orgUrl + "/products", staff).andExpect(status().isOk());
        post(orgUrl + "/products", staff, productJson("RICE-1")).andExpect(status().isForbidden());
    }

    @Test
    void archivedProductsAreHiddenUnlessRequested() throws Exception {
        long productId = createProduct(owner, orgUrl, "RICE-1");

        post(orgUrl + "/products/" + productId + "/archive", owner, "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));

        get(orgUrl + "/products", owner).andExpect(jsonPath("$.totalItems").value(0));
        get(orgUrl + "/products?includeArchived=true", owner).andExpect(jsonPath("$.totalItems").value(1));
    }

    @Test
    void listCanBePagedAndFilteredByCategory() throws Exception {
        long grainsId = createCategory(owner, orgUrl, "Grains");
        createProduct(owner, orgUrl, "RICE-1");
        createProduct(owner, orgUrl, "RICE-2");
        post(orgUrl + "/products", owner, productJsonWithCategory("WHEAT-1", grainsId));

        get(orgUrl + "/products?size=2&page=0", owner)
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
        get(orgUrl + "/products?size=2&page=1", owner)
                .andExpect(jsonPath("$.items.length()").value(1));
        get(orgUrl + "/products?categoryId=" + grainsId, owner)
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].sku").value("WHEAT-1"));
    }
}

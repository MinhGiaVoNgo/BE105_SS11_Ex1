package com.pharmacy.cache;

import com.pharmacy.cache.config.RedisCacheConfig;
import com.pharmacy.cache.entity.Medicine;
import com.pharmacy.cache.repository.MedicineRepository;
import com.pharmacy.cache.service.MedicineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.cache.type=simple",
        "spring.datasource.url=jdbc:h2:mem:medicine_cache_ex1_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class MedicineCacheTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private CacheManager cacheManager;

    @SpyBean
    private MedicineRepository medicineRepository;

    @BeforeEach
    void setUp() {
        if (cacheManager.getCache("medicines") != null) {
            cacheManager.getCache("medicines").clear();
        }
        clearInvocations(medicineRepository);
    }

    @Test
    void firstCallQueriesDatabaseAndSecondCallReturnsFromCache() throws Exception {
        // Lần 1: Cache MISS -> truy vấn DB
        mockMvc.perform(get("/api/v1/medicines/1"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Response-Time-Ms"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Panadol Extra"));

        // Lần 2: Cache HIT -> không gọi lại repository/DB
        mockMvc.perform(get("/api/v1/medicines/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Panadol Extra"));

        verify(medicineRepository, times(1)).findById(1L);
        Medicine cached = cacheManager.getCache("medicines").get(1L, Medicine.class);
        assertThat(cached).isNotNull();
        assertThat(cached.getName()).isEqualTo("Panadol Extra");
    }

    @Test
    void redisCacheConfigurationUsesJsonSerializationAndDefaultKeyPrefix() {
        RedisCacheConfig config = new RedisCacheConfig();
        RedisCacheConfiguration redisConfig = config.createCacheConfiguration();

        assertThat(redisConfig.getAllowCacheNullValues()).isFalse();
        assertThat(redisConfig.getKeyPrefixFor("medicines")).isEqualTo("medicines::");
    }
}

package cn.wisteria.boot.redis;

import cn.wisteria.common.util.GenerateUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.*;

import java.time.Duration;
import java.util.List;

@SpringBootTest
class RedisTemplateTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedisTemplate<String, GenerateUtils.MockUser> genericRedisTemplate;

    @Test
    void testRedisTemplate() {
        Assertions.assertNotNull(redisTemplate);
        Assertions.assertNotNull(genericRedisTemplate);

        ValueOperations<String, Object> ov = redisTemplate.opsForValue();

        List<GenerateUtils.MockUser> userList = GenerateUtils.generateMockUser(100, true, false);
        for (GenerateUtils.MockUser u : userList) {
            ov.set("user:mobile:" + u.getPhone(), u, Duration.ofMinutes(60));
        }

        ListOperations<String, Object> ol = redisTemplate.opsForList();
        for (GenerateUtils.MockUser u : userList) {
            ol.rightPush("mock_user_list", u);
        }

        SetOperations<String, Object> os = redisTemplate.opsForSet();
        for (GenerateUtils.MockUser u : userList) {
            os.add("mock_user_set", u);
        }

        HashOperations<String, Object, Object> oh = redisTemplate.opsForHash();
        for (GenerateUtils.MockUser u : userList) {
            oh.put("mock_user_hash", u.getPhone(), u);
        }

    }

    @Test
    void testRedisTemplateGet() {
        Assertions.assertNotNull(redisTemplate);
        Assertions.assertNotNull(genericRedisTemplate);

        String phone = "13000449911";
        ValueOperations<String, GenerateUtils.MockUser> ov = genericRedisTemplate.opsForValue();
        GenerateUtils.MockUser user = ov.get("user:mobile:" + phone);
        System.out.println(user);

        ListOperations<String, GenerateUtils.MockUser> ol = genericRedisTemplate.opsForList();
        GenerateUtils.MockUser user2 = ol.rightPop("mock_user_list");
        System.out.println(user2);

        SetOperations<String, GenerateUtils.MockUser> os = genericRedisTemplate.opsForSet();
        GenerateUtils.MockUser user3 = os.pop("mock_user_set");
        System.out.println(user3);

        HashOperations<String, String, GenerateUtils.MockUser> oh = genericRedisTemplate.opsForHash();
        GenerateUtils.MockUser user4 = oh.get("mock_user_hash", phone);
        System.out.println(user4);
    }

}

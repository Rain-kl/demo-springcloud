```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.12</version>
    <relativePath/> <!-- lookup parent from repository -->
</parent>

...

<properties>
    <java.version>17</java.version>
    <spring-cloud.version>2023.0.3</spring-cloud.version>
    <spring-cloud.alibaba.version>2023.0.1.2</spring-cloud.alibaba.version>
</properties>
<dependencyManagement>
    <dependencies>

        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-dependencies</artifactId>
            <version>${spring-cloud.alibaba.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>

    </dependencies>
</dependencyManagement>
```

# Nacos

## Start

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

```xml
spring:
  application:
    name: service-order
  cloud:
    nacos:
      server-addr: 127.0.0.1:8848
```

```xml
version: '3.8'

services:
  nacos:
    image: nacos/nacos-server:v2.4.3
    container_name: nacos
    ports:
      - "127.0.0.1:8848:8848"
      - "127.0.0.1:9848:9848"
    environment:
      - MODE=standalone
    volumes:
      - ./data:/home/nacos/data
    restart: unless-stopped

```

## 负载均衡

负载均衡远程调用,使用时需要传递 url 表达式,  Feign 的底层实现

`String url = "http://server-product/product";`

```java
@Configuration
public class OConfig {

    @LoadBalanced
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

## 配置中心

```yaml
spring:
  application:
    name: service-order
  cloud:
    nacos:
      server-addr: 127.0.0.1:8848
  config:
    import: nacos:service-order.yaml
    
    import-check:
		  enabled: true  #如果用不到配置中心, 可以关闭这个功能防止启动报错
```

```java
@Bean
ApplicationRunner init(NacosConfigManager nacosConfigManager) {
    return args -> {
        ConfigService configService = nacosConfigManager.getConfigService();
        configService.addListener("service-order.yaml", "DEFAULT_GROUP", new Listener() {
            @Override
            public Executor getExecutor() {
                return Executors.newFixedThreadPool(4);
            }

            @Override
            public void receiveConfigInfo(String s) {
                // 处理配置变更
                System.out.println("Received config change: " + s);
            }
        });
    };
}
```

```java
@ConfigurationProperties("order")
@Component
@Data
public class OrderProperties {
    private String timeout;
}
```

```java

@RefreshScope //开启自动刷新
@RestController
public class OrderController {
    @Autowired
    OrderProperties orderProperties;

    @GetMapping("/config")
    public String getConfig() {
        return "Order Service Timeout: " + orderProperties.getTimeout();
    }
}

```

# OpenFeign

## Start

```java
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

## Use

启动 Feign

```java
@EnableFeignClients  // 开启Feign客户端
@SpringBootApplication
public class OrderMainApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderMainApplication.class, args);
    }
...
```

创建  Feign 调用接口, 设置目标微服务名

```java
@FeignClient(value = "service-product",fallback =  ProductFallback.class)
public interface ProductFeignClient {

    @GetMapping("/product")
    ProductVO getProduct(@RequestParam("productId") Long productId);
}
```

兜底回调

```yaml
feign:
  sentinel:
    enabled: true
```

```java
@Component
public class ProductFallback implements ProductFeignClient {
    @Override
    public ProductVO getProduct(Long productId) {
        System.out.println("兜底方法被调用，返回默认值");
        return null;
    }
}
```

请求第三方 API

```java
//第三方 api
@FeignClient(value = "service-third-party", url = "https://xxxx.com/api")
public interface ThirdPartyFeignClient {

    @PostMapping("/data")
    void getData(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("param") String param
    );
}
```

## Feign配置

```java
@Configuration
public class FeignConfig {

    /*
     * Feign的重试配置
     */
    @Bean
    Retryer feignRetryer() {
        return new Retryer.Default(1000, 1000, 1000);
    }
}
```

```java
@Component
public class FeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        System.out.println("FeignInterceptor apply method called");
        requestTemplate.header("token", "xxxxx");
    }
}
```

# Sentinel

![image.png](attachment:2f50681e-d83f-4072-b3ab-9ac2554258d5:image.png)

```java
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
</dependency>
```

## 异常处理

![image.png](attachment:4204301d-4ba7-4e5e-a6ee-eb18511ea713:image.png)

```java
//全局自定义BlockExceptionHandler,让其返回 json 数据
@Component
public class MyBlockExceptionHandler implements BlockExceptionHandler {

    ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, String s, BlockException e) throws Exception {

        httpServletResponse.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = httpServletResponse.getWriter();

        R r = R.error("流量限制" + e.getMessage() + e.getClass() +
                "，请稍后再试！");
        String s1 = objectMapper.writeValueAsString(r);
        writer.write(s1);

        writer.flush();
        writer.close();
    }
}
```

```java
@SentinelResource(value = "createOrderAnnotation", blockHandler = "createOrderBlockHandler")
public OrderVo createOrderAnnotation(Long productId) {
    ProductVO forObject;
    Entry entry = null;
    try {
        entry = SphU.entry("remote call");
        forObject = productFeignClient.getProduct(productId);
    } catch (BlockException e) {
        System.out.println("Blocked by Sentinel: " + e.getMessage());
        throw new RuntimeException("Blocked by Sentinel: " + e.getMessage(), e);
    } finally {
        if (entry != null) {
            entry.exit();
        }
    }
    return new OrderVo(1L, 123L, forObject, 99.99);
}

//BlockException仅被限流时调用(优先)
public OrderVo createOrderBlockHandler(Long productId, BlockException e) {
    return new OrderVo(null, null, null, 0.0);
}

//Throwable限流和出现业务异常时调用
public OrderVo createOrderFallback(Long productId, Throwable e) {
      return new OrderVo(null, null, null, 0.0);
  }
```

## 流控

![image.png](attachment:245790d4-7acb-4763-bb2d-eaf6cb7c7eea:image.png)

![image.png](attachment:5b0ed222-5577-404a-889f-7287dc681095:image.png)

## 熔断

![image.png](attachment:cd917b05-7607-46c1-ba3a-af8d2a0e2fc4:image.png)

# Gateway

![image.png](attachment:5a7f37c9-273a-4c7f-b3fd-93238e7fc6ef:image.png)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-loadbalancer</artifactId>
    </dependency>
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-gateway</artifactId>
    </dependency>
</dependencies>
```

```java
@Component
@Slf4j
public class RtGlobalFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        URI uri = request.getURI();
        long start = System.currentTimeMillis();
        System.out.println("Request URI: " + uri+
                           ", Method: " + request.getMethod() +
                           ", Headers: " + request.getHeaders());
        Mono<Void> filter = chain.filter(exchange).doFinally(
                signalType -> {
                    long cost = System.currentTimeMillis() - start;
                    System.out.println("Response Status: " + response.getStatusCode() +
                                       ", Cost Time: " + cost + "ms" +
                                       ", Request URI: " + uri);
                }
        );
        return filter;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
```

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: order-route
          uri: lb://service-order
          predicates:
            - Path=/order
```

# Seata

![image.png](attachment:69a18b2a-8b84-40f1-92c9-c7e5ec20f457:image.png)
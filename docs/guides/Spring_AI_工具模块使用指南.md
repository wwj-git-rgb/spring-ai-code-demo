# Spring AI 工具模块 (Tool Module) 完整使用指南

## 目录
- [1. 模块概述](#1-模块概述)
- [2. 核心架构](#2-核心架构)
- [3. 核心概念](#3-核心概念)
- [4. 使用方法](#4-使用方法)
- [5. 实际示例](#5-实际示例)
- [6. 最佳实践](#6-最佳实践)

---

## 1. 模块概述

Spring AI 工具模块是 Spring AI 框架的核心组件之一，提供了完整的工具调用（Tool Calling）功能。该模块允许 AI 模型调用外部函数和方法，实现更强大的交互能力。

### 1.1 主要特性

- **多种工具定义方式**：支持注解、函数式、方法调用等多种定义方式
- **类型安全**：强类型支持，编译时类型检查
- **灵活的执行机制**：支持同步和异步执行
- **丰富的元数据支持**：工具描述、输入模式、返回类型等
- **Spring 集成**：与 Spring 框架深度集成
- **可扩展架构**：支持自定义工具解析器和转换器

### 1.2 技术栈

- **Java 17+**
- **Spring Framework 6.x**
- **Spring Boot 3.x**
- **Jackson JSON 处理**
- **反射机制**

---

## 2. 核心架构

### 2.1 模块结构

```
org.springframework.ai.tool/
├── annotation/           # 注解定义
│   └── Tool.java        # @Tool 注解
├── definition/          # 工具定义
│   ├── ToolDefinition.java
│   └── DefaultToolDefinition.java
├── execution/           # 执行相关
│   ├── ToolCallResultConverter.java
│   ├── DefaultToolCallResultConverter.java
│   ├── ToolExecutionException.java
│   └── ToolExecutionExceptionProcessor.java
├── function/            # 函数式工具
│   └── FunctionToolCallback.java
├── method/              # 方法调用工具
│   ├── MethodToolCallback.java
│   └── MethodToolCallbackProvider.java
├── metadata/            # 元数据
│   ├── ToolMetadata.java
│   └── DefaultToolMetadata.java
├── observation/         # 观察和监控
├── resolution/          # 工具解析
├── support/             # 工具支持
├── ToolCallback.java    # 工具回调接口
├── ToolCallbackProvider.java
└── StaticToolCallbackProvider.java
```

### 2.2 核心接口关系

- **ToolCallback**: 工具回调接口，定义工具的基本行为
- **ToolDefinition**: 工具定义接口，描述工具的基本信息
- **ToolMetadata**: 工具元数据接口，提供额外配置信息
- **ToolCallResultConverter**: 结果转换器接口，处理返回值转换

---

## 3. 核心概念

### 3.1 ToolCallback（工具回调）

`ToolCallback` 是工具模块的核心接口，定义了工具的基本行为：

```java
public interface ToolCallback {
    // 获取工具定义
    ToolDefinition getToolDefinition();
    
    // 获取工具元数据
    default ToolMetadata getToolMetadata() {
        return ToolMetadata.builder().build();
    }
    
    // 执行工具调用
    String call(String toolInput);
    
    // 带上下文的工具调用
    default String call(String toolInput, @Nullable ToolContext toolContext) {
        if (toolContext != null && !toolContext.getContext().isEmpty()) {
            throw new UnsupportedOperationException("Tool context is not supported!");
        }
        return call(toolInput);
    }
}
```

### 3.2 ToolDefinition（工具定义）

`ToolDefinition` 定义了工具的基本信息，供 AI 模型理解和使用：

```java
public interface ToolDefinition {
    // 工具名称（唯一标识）
    String name();
    
    // 工具描述
    String description();
    
    // 输入参数模式（JSON Schema）
    String inputSchema();
}
```

### 3.3 ToolMetadata（工具元数据）

`ToolMetadata` 提供工具的额外配置信息：

```java
public interface ToolMetadata {
    // 是否直接返回结果给用户
    default boolean returnDirect() {
        return false;
    }
}
```

### 3.4 ToolCallResultConverter（结果转换器）

负责将工具执行结果转换为 AI 模型可理解的字符串格式：

```java
@FunctionalInterface
public interface ToolCallResultConverter {
    String convert(@Nullable Object result, @Nullable Type returnType);
}
```

---

## 4. 使用方法

### 4.1 注解方式定义工具

#### 4.1.1 基本注解使用

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class WeatherService {
    
    @Tool(name = "getWeather", description = "获取指定城市的天气信息")
    public WeatherInfo getWeather(String city) {
        // 实现天气查询逻辑
        return new WeatherInfo(city, "晴天", 25);
    }
    
    @Tool(name = "getForecast", description = "获取未来天气预报")
    public List<WeatherInfo> getForecast(String city, int days) {
        // 实现天气预报逻辑
        return Arrays.asList(
            new WeatherInfo(city, "晴天", 25),
            new WeatherInfo(city, "多云", 22)
        );
    }
}
```

#### 4.1.2 高级注解配置

```java
@Component
public class AdvancedToolService {
    
    @Tool(
        name = "processImage",
        description = "处理图片并返回分析结果",
        returnDirect = true,
        resultConverter = CustomResultConverter.class
    )
    public ImageAnalysisResult processImage(ImageRequest request) {
        // 图片处理逻辑
        return new ImageAnalysisResult("图片分析完成", 0.95);
    }
}
```

### 4.2 函数式方式定义工具

#### 4.2.1 基本函数工具

```java
import org.springframework.ai.tool.function.FunctionToolCallback;

// 定义输入输出类型
public record CalculatorRequest(int a, int b, String operation) {}
public record CalculatorResponse(int result, String operation) {}

// 创建函数工具
FunctionToolCallback<CalculatorRequest, CalculatorResponse> calculatorTool = 
    FunctionToolCallback.builder("calculator", (request, context) -> {
        int result = switch (request.operation()) {
            case "add" -> request.a() + request.b();
            case "subtract" -> request.a() - request.b();
            case "multiply" -> request.a() * request.b();
            case "divide" -> request.a() / request.b();
            default -> throw new IllegalArgumentException("未知操作: " + request.operation());
        };
        return new CalculatorResponse(result, request.operation());
    })
    .description("执行基本数学运算")
    .inputType(CalculatorRequest.class)
    .build();
```

#### 4.2.2 无参数工具

```java
// 无输入参数的工具
FunctionToolCallback<Void, String> timeTool = 
    FunctionToolCallback.builder("getCurrentTime", () -> 
        LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    )
    .description("获取当前时间")
    .inputType(Void.class)
    .build();
```

### 4.3 方法调用方式

#### 4.3.1 静态方法工具

```java
public class StaticTools {
    
    public static String formatDate(String dateString) {
        try {
            LocalDate date = LocalDate.parse(dateString);
            return date.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
        } catch (Exception e) {
            return "日期格式错误: " + dateString;
        }
    }
    
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 计算两点间距离的算法
        double R = 6371; // 地球半径（公里）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }
}
```

#### 4.3.2 企业级服务方法工具

在企业级应用中，工具方法通常返回强类型的DataResponse对象，确保类型安全和统一的错误处理：

```java
@Service
public class AgentService {
    
    @Autowired
    private AiLPHAHttpClient httpClient;
    
    @Tool(description = "获取探针配置信息")
    @LogOperation(value = "获取探针配置")
    @MonitorPerformance(description = "获取探针配置")
    @HandleException(value = "获取探针配置异常处理")
    public DataResponse<AgentConfig> getAgentConfig(
            @ToolParam(description = "探针标识码") String agentCode,
            @ToolParam(description = "规则版本") String ruleVersion,
            @ToolParam(description = "配置版本") String version) {
        try {
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();
            if (ruleVersion != null) params.put("ruleVersion", ruleVersion);
            if (version != null) params.put("version", version);
            
            // 发送请求并获取强类型响应
            DataResponse<AgentConfig> response = httpClient.get(
                apiConfig.getEndpoints().getAgent().getConfig() + "/" + agentCode, 
                params, 
                AgentConfig.class
            );
            
            log.info("获取探针配置成功，探针: {}", agentCode);
            return response;
        } catch (Exception e) {
            log.error("获取探针配置失败，探针: {}", agentCode, e);
            throw ServiceException.serviceCallFailed("探针配置", "查询", e);
        }
    }
    
    @Tool(description = "记录探针事件")
    @LogOperation(value = "记录探针事件")
    @MonitorPerformance(description = "记录探针事件")
    @HandleException(value = "记录探针事件异常处理")
    public DataResponse<AgentEvent> getAgentEvents(
            @ToolParam(description = "探针标识码") String agentCode,
            @ToolParam(description = "事件类型") String eventType,
            @ToolParam(description = "事件状态") String status,
            @ToolParam(description = "事件消息") String message,
            @ToolParam(description = "事件结果") Boolean result) {
        try {
            var req = AgentEventsQueryRequest.builder()
                    .agentCode(agentCode)
                    .eventType(eventType)
                    .status(status)
                    .message(message)
                    .result(result)
                    .build();
            return httpClient.post(apiConfig.getEndpoints().getAgent().getEvents(), req, AgentEvent.class);
        } catch (Exception e) {
            log.error("记录探针事件失败", e);
            throw ServiceException.serviceCallFailed("记录探针事件", "操作", e);
        }
    }
}
```

#### 4.3.3 DataResponse强类型响应

DataResponse是统一的响应包装器，提供类型安全和统一的错误处理：

```java
// 强类型响应示例
@Data
@Builder
public class AgentConfig {
    private String agentCode;
    private String agentType;
    private String softVersion;
    private String config;
    private Long version;
    private Long createTime;
    private Long updateTime;
}

// 统一响应格式
public class DataResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
    private Long timestamp;
    
    // 成功响应
    public static <T> DataResponse<T> success(T data) {
        return DataResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }
    
    // 错误响应
    public static <T> DataResponse<T> error(String errorCode, String message) {
        return DataResponse.<T>builder()
                .success(false)
                .errorCode(errorCode)
                .message(message)
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
```
```

### 4.4 工具提供者配置

#### 4.4.1 静态工具提供者

```java
@Configuration
public class ToolConfiguration {
    
    @Bean
    public ToolCallbackProvider toolCallbackProvider() {
        return ToolCallbackProvider.from(
            // 函数式工具
            calculatorTool,
            timeTool,
            
            // 方法工具
            new MethodToolCallback(
                ToolDefinition.builder()
                    .name("formatDate")
                    .description("格式化日期字符串")
                    .inputSchema("{\"type\":\"string\"}")
                    .build(),
                ToolMetadata.builder().build(),
                StaticTools.class.getMethod("formatDate", String.class),
                null,
                null
            )
        );
    }
}
```

### 4.5 自定义结果转换器

```java
public class CustomResultConverter implements ToolCallResultConverter {
    
    @Override
    public String convert(@Nullable Object result, @Nullable Type returnType) {
        if (result == null) {
            return "null";
        }
        
        // 处理特殊类型
        if (result instanceof ImageAnalysisResult) {
            ImageAnalysisResult analysis = (ImageAnalysisResult) result;
            return String.format("分析结果: %s (置信度: %.2f)", 
                analysis.description(), analysis.confidence());
        }
        
        if (result instanceof List) {
            List<?> list = (List<?>) result;
            return list.stream()
                .map(Object::toString)
                .collect(Collectors.joining(", ", "[", "]"));
        }
        
        // 默认JSON转换
        return JsonParser.toJson(result);
    }
}
```

---

## 5. 实际示例

### 5.1 完整的天气服务示例

```java
// 数据模型
public record WeatherRequest(String city, String date) {}
public record WeatherInfo(String city, String condition, int temperature, String date) {}

// 天气服务
@Component
public class WeatherService {
    
    @Tool(name = "getCurrentWeather", description = "获取指定城市的当前天气")
    public WeatherInfo getCurrentWeather(String city) {
        // 模拟天气API调用
        return new WeatherInfo(city, "晴天", 25, LocalDate.now().toString());
    }
    
    @Tool(name = "getWeatherForecast", description = "获取指定城市的天气预报")
    public List<WeatherInfo> getWeatherForecast(WeatherRequest request) {
        List<WeatherInfo> forecast = new ArrayList<>();
        LocalDate startDate = LocalDate.parse(request.date());
        
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            String condition = i % 2 == 0 ? "晴天" : "多云";
            int temp = 20 + (int)(Math.random() * 10);
            forecast.add(new WeatherInfo(request.city(), condition, temp, date.toString()));
        }
        
        return forecast;
    }
    
    @Tool(name = "getWeatherAlerts", description = "获取天气预警信息")
    public String getWeatherAlerts(String city) {
        // 模拟预警检查
        if ("北京".equals(city)) {
            return "北京地区今日有暴雨预警，请注意防范";
        }
        return city + "地区天气正常，无预警信息";
    }
}
```

### 5.2 文件处理工具示例

```java
@Component
public class FileProcessingService {
    
    @Tool(name = "readFile", description = "读取文件内容")
    public String readFile(String filePath) {
        try {
            return Files.readString(Paths.get(filePath));
        } catch (IOException e) {
            return "读取文件失败: " + e.getMessage();
        }
    }
    
    @Tool(name = "writeFile", description = "写入文件内容")
    public String writeFile(String filePath, String content) {
        try {
            Files.writeString(Paths.get(filePath), content);
            return "文件写入成功: " + filePath;
        } catch (IOException e) {
            return "写入文件失败: " + e.getMessage();
        }
    }
    
    @Tool(name = "listFiles", description = "列出目录中的文件")
    public List<String> listFiles(String directory) {
        try {
            return Files.list(Paths.get(directory))
                .map(Path::getFileName)
                .map(Path::toString)
                .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of("列出文件失败: " + e.getMessage());
        }
    }
}
```

---

## 6. 最佳实践

### 6.1 工具设计原则

#### 6.1.1 单一职责原则
```java
// ✅ 好的设计：每个工具只做一件事
@Tool(name = "calculateSum", description = "计算两个数的和")
public int calculateSum(int a, int b) {
    return a + b;
}

@Tool(name = "calculateProduct", description = "计算两个数的积")
public int calculateProduct(int a, int b) {
    return a * b;
}
```

#### 6.1.2 强类型响应原则
```java
// ✅ 好的设计：使用强类型DataResponse
@Tool(description = "获取用户信息")
public DataResponse<UserInfo> getUserInfo(String userId) {
    try {
        UserInfo user = userRepository.findById(userId);
        return DataResponse.success(user);
    } catch (Exception e) {
        return DataResponse.error("USER_NOT_FOUND", "用户不存在: " + userId);
    }
}

// ❌ 避免的设计：使用泛型String或Map
@Tool(description = "获取用户信息")
public String getUserInfo(String userId) {
    // 返回JSON字符串，缺乏类型安全
    return "{\"userId\":\"" + userId + "\",\"name\":\"张三\"}";
}
```

#### 6.1.3 统一错误处理原则
```java
// ✅ 好的设计：统一的错误处理
@Tool(description = "查询资产详情")
public DataResponse<AssetDetail> getAssetDetail(String assetId) {
    try {
        // 参数验证
        if (StrUtil.isBlank(assetId)) {
            return DataResponse.error("INVALID_PARAMETER", "资产ID不能为空");
        }
        
        // 业务逻辑
        AssetDetail asset = assetRepository.findById(assetId);
        if (asset == null) {
            return DataResponse.error("ASSET_NOT_FOUND", "资产不存在: " + assetId);
        }
        
        return DataResponse.success(asset);
    } catch (Exception e) {
        log.error("查询资产详情失败，资产ID: {}", assetId, e);
        return DataResponse.error("INTERNAL_ERROR", "系统内部错误");
    }
}
```

#### 6.1.2 清晰的命名和描述
```java
// ✅ 好的命名和描述
@Tool(
    name = "getUserProfileById",
    description = "根据用户ID获取用户详细信息，包括姓名、邮箱、注册时间等"
)
public UserProfile getUserProfile(String userId) {
    // 实现逻辑
}
```

#### 6.1.3 错误处理
```java
@Tool(name = "divideNumbers", description = "除法运算")
public String divideNumbers(double a, double b) {
    try {
        if (b == 0) {
            return "错误：除数不能为零";
        }
        double result = a / b;
        return String.format("%.2f", result);
    } catch (Exception e) {
        return "计算错误: " + e.getMessage();
    }
}
```

### 6.2 性能优化

#### 6.2.1 异步处理
```java
@Component
public class AsyncProcessingService {
    
    @Async
    @Tool(name = "processLargeFile", description = "异步处理大文件")
    public CompletableFuture<String> processLargeFile(String filePath) {
        return CompletableFuture.supplyAsync(() -> {
            // 耗时处理逻辑
            return "文件处理完成";
        });
    }
}
```

#### 6.2.2 缓存机制
```java
@Component
public class CachedWeatherService {
    
    private final Map<String, WeatherInfo> cache = new ConcurrentHashMap<>();
    
    @Tool(name = "getCachedWeather", description = "获取缓存的天气信息")
    public WeatherInfo getCachedWeather(String city) {
        return cache.computeIfAbsent(city, this::fetchWeatherFromAPI);
    }
    
    private WeatherInfo fetchWeatherFromAPI(String city) {
        // 从API获取天气信息
        return new WeatherInfo(city, "晴天", 25);
    }
}
```

### 6.3 安全性考虑

#### 6.3.1 输入验证
```java
@Component
public class SecureFileService {
    
    @Tool(name = "readSecureFile", description = "安全读取文件")
    public String readSecureFile(String filePath) {
        // 验证文件路径
        Path path = Paths.get(filePath).normalize();
        if (!path.startsWith(Paths.get("/safe/directory"))) {
            return "错误：不允许访问该目录";
        }
        
        // 验证文件扩展名
        String extension = getFileExtension(filePath);
        if (!Arrays.asList("txt", "md", "json").contains(extension)) {
            return "错误：不支持的文件类型";
        }
        
        try {
            return Files.readString(path);
        } catch (IOException e) {
            return "读取文件失败: " + e.getMessage();
        }
    }
    
    private String getFileExtension(String filePath) {
        int lastDot = filePath.lastIndexOf('.');
        return lastDot > 0 ? filePath.substring(lastDot + 1) : "";
    }
}
```

---

## 总结

Spring AI 工具模块提供了一个强大而灵活的工具调用框架，支持多种定义方式和执行模式。通过合理使用注解、函数式编程和方法调用，可以轻松构建复杂的 AI 应用。

关键要点：
1. **选择合适的工具定义方式**：注解方式适合简单工具，函数式方式适合复杂逻辑
2. **注重工具设计**：遵循单一职责原则，提供清晰的命名和描述
3. **考虑性能和安全性**：使用异步处理、缓存机制，注意输入验证和权限控制
4. **充分利用高级特性**：自定义解析器、执行监控、动态注册等

通过本指南的学习，您应该能够熟练使用 Spring AI 工具模块构建强大的 AI 应用。

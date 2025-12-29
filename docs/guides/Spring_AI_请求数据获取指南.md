# Spring AI 请求数据获取完整指南

## 目录
- [1. 概述](#1-概述)
- [2. 数据获取的各个层面](#2-数据获取的各个层面)
- [3. 消息层面的数据获取](#3-消息层面的数据获取)
- [4. 提示层面的数据获取](#4-提示层面的数据获取)
- [5. 工具调用中的数据获取](#5-工具调用中的数据获取)
- [6. 上下文数据获取](#6-上下文数据获取)
- [7. 实际应用示例](#7-实际应用示例)
- [8. 最佳实践](#8-最佳实践)

---

## 1. 概述

在Spring AI框架中，请求数据可以从多个层面和组件中获取。理解这些数据获取方式对于构建强大的AI应用至关重要。

### 1.1 数据获取的主要位置

- **消息层面**：从Message对象中获取文本内容和元数据
- **提示层面**：从Prompt对象中获取消息列表和选项
- **工具调用**：从ToolCallback中获取输入参数和上下文
- **响应层面**：从ChatResponse中获取生成结果
- **上下文层面**：从ToolContext中获取上下文信息

---

## 2. 数据获取的各个层面

### 2.1 数据流向图

```
用户输入 → UserMessage → Prompt → ChatClient → ChatModel → ChatResponse
    ↓           ↓         ↓         ↓           ↓           ↓
  文本内容    消息数据   提示数据   请求数据    模型数据    响应数据
    ↓           ↓         ↓         ↓           ↓           ↓
  元数据      媒体内容   选项配置   上下文      工具调用    生成结果
```

### 2.2 核心数据接口

```java
// 基础内容接口
public interface Content {
    String getText();                    // 获取文本内容
    Map<String, Object> getMetadata();   // 获取元数据
}

// 消息接口
public interface Message extends Content {
    MessageType getMessageType();        // 获取消息类型
}

// 提示接口
public interface ModelRequest<T> {
    T getInstructions();                 // 获取指令数据
    ChatOptions getOptions();            // 获取选项配置
}
```

---

## 3. 消息层面的数据获取

### 3.1 UserMessage 数据获取

```java
// 创建用户消息
UserMessage userMessage = new UserMessage("你好，请帮我分析这段代码");

// 获取文本内容
String text = userMessage.getText();
// 结果: "你好，请帮我分析这段代码"

// 获取元数据
Map<String, Object> metadata = userMessage.getMetadata();
// 结果: {messageType=USER}

// 获取媒体内容
List<Media> media = userMessage.getMedia();
// 结果: 媒体文件列表

// 使用Builder模式创建带元数据的消息
UserMessage messageWithMetadata = UserMessage.builder()
    .text("分析代码")
    .metadata(Map.of("userId", "123", "sessionId", "abc"))
    .build();

// 获取自定义元数据
String userId = (String) messageWithMetadata.getMetadata().get("userId");
// 结果: "123"
```

### 3.2 SystemMessage 数据获取

```java
// 创建系统消息
SystemMessage systemMessage = new SystemMessage("你是一个专业的代码分析助手");

// 获取系统指令
String systemInstruction = systemMessage.getText();
// 结果: "你是一个专业的代码分析助手"

// 获取消息类型
MessageType messageType = systemMessage.getMessageType();
// 结果: SYSTEM
```

### 3.3 AssistantMessage 数据获取

```java
// 从响应中获取助手消息
AssistantMessage assistantMessage = chatResponse.getResult().getMessage();

// 获取助手回复内容
String assistantResponse = assistantMessage.getText();
// 结果: 助手的回复文本

// 获取工具调用信息
List<ToolCall> toolCalls = assistantMessage.getToolCalls();
// 结果: 工具调用列表
```

---

## 4. 提示层面的数据获取

### 4.1 Prompt 数据获取

```java
// 创建提示
Prompt prompt = new Prompt("分析这段代码的性能问题");

// 获取所有消息
List<Message> messages = prompt.getInstructions();
// 结果: 消息列表

// 获取系统消息
SystemMessage systemMessage = prompt.getSystemMessage();
// 结果: 第一个系统消息

// 获取用户消息
UserMessage userMessage = prompt.getUserMessage();
// 结果: 最后一个用户消息

// 获取所有用户消息
List<UserMessage> userMessages = prompt.getUserMessages();
// 结果: 所有用户消息列表

// 获取提示内容
String contents = prompt.getContents();
// 结果: 所有消息的文本内容拼接

// 获取聊天选项
ChatOptions options = prompt.getOptions();
// 结果: 聊天配置选项
```

### 4.2 PromptTemplate 数据获取

```java
// 创建提示模板
PromptTemplate template = new PromptTemplate("分析{language}代码：{code}");

// 渲染模板并获取数据
Prompt prompt = template.create(Map.of(
    "language", "Java",
    "code", "public class Test {}"
));

// 获取渲染后的内容
String renderedContent = prompt.getContents();
// 结果: "分析Java代码：public class Test {}"

// 获取参数化的消息
List<Message> messages = prompt.getInstructions();
UserMessage userMessage = prompt.getUserMessage();
String userInput = userMessage.getText();
// 结果: "分析Java代码：public class Test {}"
```

---

## 5. 工具调用中的数据获取

### 5.1 ToolCallback 中的数据获取

```java
@Component
public class CodeAnalysisTool {
    
    @Tool(name = "analyzeCode", description = "分析代码质量")
    public String analyzeCode(String code, String language) {
        // 从工具输入中获取数据
        // code: 用户提供的代码
        // language: 编程语言
        
        return "代码分析结果...";
    }
    
    // 使用函数式方式
    public FunctionToolCallback<AnalysisRequest, AnalysisResult> createAnalysisTool() {
        return FunctionToolCallback.builder("analyzeCode", (request, context) -> {
            // 从请求对象中获取数据
            String code = request.code();
            String language = request.language();
            
            // 从上下文中获取数据
            Map<String, Object> toolContext = context.getContext();
            String userId = (String) toolContext.get("userId");
            
            return new AnalysisResult("分析完成");
        })
        .description("分析代码质量")
        .inputType(AnalysisRequest.class)
        .build();
    }
}

// 请求数据类
public record AnalysisRequest(String code, String language) {}
public record AnalysisResult(String result) {}
```

### 5.2 工具输入参数获取

```java
// 在工具回调中获取输入参数
@Override
public String call(String toolInput, @Nullable ToolContext toolContext) {
    // 解析JSON输入
    AnalysisRequest request = JsonParser.fromJson(toolInput, AnalysisRequest.class);
    
    // 获取各个参数
    String code = request.code();
    String language = request.language();
    
    // 从上下文中获取额外数据
    if (toolContext != null) {
        Map<String, Object> context = toolContext.getContext();
        String userId = (String) context.get("userId");
        String sessionId = (String) context.get("sessionId");
    }
    
    return "分析结果";
}
```

---

## 6. 上下文数据获取

### 6.1 ToolContext 数据获取

```java
// 创建工具上下文
Map<String, Object> contextData = new HashMap<>();
contextData.put("userId", "123");
contextData.put("sessionId", "abc");
contextData.put("userRole", "developer");

ToolContext toolContext = new ToolContext(contextData);

// 获取上下文数据
Map<String, Object> context = toolContext.getContext();
String userId = (String) context.get("userId");
String sessionId = (String) context.get("sessionId");
String userRole = (String) context.get("userRole");

// 获取工具调用历史
List<Message> toolCallHistory = toolContext.getToolCallHistory();
```

### 6.2 ChatClient 上下文数据获取

```java
// 在ChatClient中使用上下文
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultToolContext(Map.of("userId", "123"))
    .build();

// 在请求中添加上下文
ChatClientResponse response = chatClient.prompt("分析代码")
    .toolContext(Map.of("sessionId", "abc"))
    .call();

// 从响应中获取上下文
Map<String, Object> responseContext = response.context();
String userId = (String) responseContext.get("userId");
String sessionId = (String) responseContext.get("sessionId");
```

---

## 7. 实际应用示例

### 7.1 完整的代码分析工具示例

```java
@Component
public class CodeAnalysisService {
    
    @Tool(name = "analyzeCodeQuality", description = "分析代码质量并提供改进建议")
    public CodeAnalysisResult analyzeCodeQuality(CodeAnalysisRequest request) {
        // 从请求中获取数据
        String code = request.code();
        String language = request.language();
        String analysisType = request.analysisType();
        
        // 执行代码分析
        List<String> issues = analyzeCode(code, language);
        List<String> suggestions = generateSuggestions(issues);
        
        return new CodeAnalysisResult(issues, suggestions, language);
    }
    
    private List<String> analyzeCode(String code, String language) {
        // 代码分析逻辑
        List<String> issues = new ArrayList<>();
        
        // 检查代码长度
        if (code.length() > 1000) {
            issues.add("代码过长，建议拆分");
        }
        
        // 检查命名规范
        if (language.equals("Java") && !code.contains("public class")) {
            issues.add("Java代码应该包含public class声明");
        }
        
        return issues;
    }
    
    private List<String> generateSuggestions(List<String> issues) {
        // 生成改进建议
        return issues.stream()
            .map(issue -> "建议: " + issue)
            .collect(Collectors.toList());
    }
}

// 数据模型
public record CodeAnalysisRequest(
    String code,
    String language,
    String analysisType
) {}

public record CodeAnalysisResult(
    List<String> issues,
    List<String> suggestions,
    String language
) {}
```

### 7.2 带上下文的聊天服务示例

```java
@Service
public class ChatService {
    
    private final ChatClient chatClient;
    
    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    public ChatResponse chatWithContext(String userMessage, String userId, String sessionId) {
        // 创建上下文数据
        Map<String, Object> context = Map.of(
            "userId", userId,
            "sessionId", sessionId,
            "timestamp", System.currentTimeMillis()
        );
        
        // 发送请求并获取响应
        ChatClientResponse response = chatClient.prompt(userMessage)
            .toolContext(context)
            .call();
        
        // 从响应中获取数据
        ChatResponse chatResponse = response.chatResponse();
        Map<String, Object> responseContext = response.context();
        
        // 处理响应数据
        if (chatResponse != null) {
            String content = chatResponse.getResult().getOutput().getContent();
            System.out.println("AI回复: " + content);
        }
        
        // 获取上下文数据
        String responseUserId = (String) responseContext.get("userId");
        String responseSessionId = (String) responseContext.get("sessionId");
        
        return chatResponse;
    }
}
```

### 7.3 消息处理示例

```java
@Component
public class MessageProcessor {
    
    public void processUserMessage(UserMessage userMessage) {
        // 获取消息文本
        String text = userMessage.getText();
        System.out.println("用户消息: " + text);
        
        // 获取消息元数据
        Map<String, Object> metadata = userMessage.getMetadata();
        String messageType = (String) metadata.get("messageType");
        System.out.println("消息类型: " + messageType);
        
        // 获取媒体内容
        List<Media> media = userMessage.getMedia();
        if (!media.isEmpty()) {
            System.out.println("包含媒体文件: " + media.size() + " 个");
            media.forEach(m -> {
                System.out.println("媒体类型: " + m.getMimeType());
                System.out.println("媒体数据: " + m.getData());
            });
        }
        
        // 处理自定义元数据
        String userId = (String) metadata.get("userId");
        if (userId != null) {
            System.out.println("用户ID: " + userId);
        }
    }
    
    public void processPrompt(Prompt prompt) {
        // 获取所有消息
        List<Message> messages = prompt.getInstructions();
        System.out.println("提示包含 " + messages.size() + " 条消息");
        
        // 获取系统消息
        SystemMessage systemMessage = prompt.getSystemMessage();
        String systemText = systemMessage.getText();
        System.out.println("系统指令: " + systemText);
        
        // 获取用户消息
        UserMessage userMessage = prompt.getUserMessage();
        String userText = userMessage.getText();
        System.out.println("用户输入: " + userText);
        
        // 获取聊天选项
        ChatOptions options = prompt.getOptions();
        if (options != null) {
            System.out.println("聊天选项: " + options);
        }
    }
}
```

---

## 8. 最佳实践

### 8.1 数据获取的最佳实践

#### 8.1.1 类型安全的数据获取

```java
// ✅ 好的做法：使用强类型的数据类
public record UserRequest(String message, String userId, String sessionId) {}

@Tool(name = "processUserRequest")
public String processUserRequest(UserRequest request) {
    // 类型安全的数据获取
    String message = request.message();
    String userId = request.userId();
    String sessionId = request.sessionId();
    
    return "处理完成";
}

// ❌ 不好的做法：使用Map获取数据
@Tool(name = "processUserRequest")
public String processUserRequest(Map<String, Object> request) {
    // 类型不安全的数据获取
    String message = (String) request.get("message");
    String userId = (String) request.get("userId");
    
    return "处理完成";
}
```

#### 8.1.2 空值安全的数据获取

```java
// ✅ 好的做法：安全的空值检查
public String processMessage(@Nullable UserMessage userMessage) {
    if (userMessage == null) {
        return "没有用户消息";
    }
    
    String text = userMessage.getText();
    if (text == null || text.trim().isEmpty()) {
        return "用户消息为空";
    }
    
    return "处理消息: " + text;
}

// ✅ 好的做法：使用Optional
public String processMessage(Optional<UserMessage> userMessage) {
    return userMessage
        .map(UserMessage::getText)
        .filter(text -> !text.trim().isEmpty())
        .map(text -> "处理消息: " + text)
        .orElse("没有有效消息");
}
```

#### 8.1.3 上下文数据的合理使用

```java
// ✅ 好的做法：合理使用上下文数据
public class ContextAwareService {
    
    public String processWithContext(String input, ToolContext context) {
        Map<String, Object> contextData = context.getContext();
        
        // 获取必要的上下文信息
        String userId = (String) contextData.get("userId");
        String sessionId = (String) contextData.get("sessionId");
        
        // 验证必要的上下文数据
        if (userId == null) {
            throw new IllegalArgumentException("缺少用户ID");
        }
        
        // 使用上下文数据
        return String.format("用户 %s 在会话 %s 中: %s", userId, sessionId, input);
    }
}
```

### 8.2 性能优化建议

#### 8.2.1 避免重复解析

```java
// ✅ 好的做法：缓存解析结果
@Component
public class EfficientMessageProcessor {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public void processMessage(String jsonInput) {
        try {
            // 一次性解析JSON
            JsonNode jsonNode = objectMapper.readTree(jsonInput);
            
            // 多次使用解析结果
            String message = jsonNode.get("message").asText();
            String userId = jsonNode.get("userId").asText();
            String sessionId = jsonNode.get("sessionId").asText();
            
            // 处理数据...
        } catch (Exception e) {
            throw new RuntimeException("JSON解析失败", e);
        }
    }
}
```

#### 8.2.2 合理使用流式处理

```java
// ✅ 好的做法：流式处理大量数据
public void processLargeMessageList(List<Message> messages) {
    messages.stream()
        .filter(message -> message instanceof UserMessage)
        .map(message -> (UserMessage) message)
        .map(UserMessage::getText)
        .filter(text -> text != null && !text.trim().isEmpty())
        .forEach(this::processMessage);
}
```

### 8.3 错误处理最佳实践

```java
// ✅ 好的做法：完善的错误处理
public class RobustDataProcessor {
    
    public String processData(String input, ToolContext context) {
        try {
            // 验证输入
            if (input == null || input.trim().isEmpty()) {
                return "错误：输入不能为空";
            }
            
            // 验证上下文
            if (context == null) {
                return "错误：缺少上下文信息";
            }
            
            Map<String, Object> contextData = context.getContext();
            String userId = (String) contextData.get("userId");
            
            if (userId == null) {
                return "错误：缺少用户ID";
            }
            
            // 处理数据
            return "处理成功: " + input + " (用户: " + userId + ")";
            
        } catch (Exception e) {
            return "处理失败: " + e.getMessage();
        }
    }
}
```

---

## 总结

Spring AI框架提供了丰富的数据获取方式，从消息、提示、工具调用到上下文等多个层面。通过合理使用这些数据获取方法，可以构建功能强大、类型安全、性能优良的AI应用。

关键要点：
1. **选择合适的获取方式**：根据具体需求选择最合适的数据获取方法
2. **确保类型安全**：使用强类型的数据类而不是Map
3. **处理空值情况**：始终进行空值检查和验证
4. **合理使用上下文**：在需要时传递和使用上下文数据
5. **优化性能**：避免重复解析，合理使用流式处理
6. **完善错误处理**：提供友好的错误信息和异常处理

通过本指南的学习，您应该能够熟练地从Spring AI框架的各个组件中获取和处理请求数据。

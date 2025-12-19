package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class GenerateJokeNode implements NodeAction {
  private final ChatClient chatClient;

  public GenerateJokeNode(ChatClient chatClient) {
    this.chatClient = chatClient;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    System.out.println("优化Joke");
    // 从State中获取生成笑话的主题
    String topic = state.value("topic", "");
    // 把主题交给大模型进行翻译
    PromptTemplate promptTemplate = new PromptTemplate("你是一个笑话生成专家，能 够基于给定的主题生成笑话。" +
      "要求只返回最终生成的笑话，不要返回其他信息。 给定的主题:{topic}");
    promptTemplate.add("topic", topic);
    String joke = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    // 将大模型生成的笑话存入State
    return Map.of("joke", joke.trim());
  }
}

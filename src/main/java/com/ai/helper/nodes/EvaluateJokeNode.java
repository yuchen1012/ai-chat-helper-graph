package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class EvaluateJokeNode implements NodeAction {
  private final ChatClient chatClient;

  public EvaluateJokeNode(ChatClient chatClient) {
    this.chatClient = chatClient;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取需要评估的笑话
    String joke = state.value("joke", "");
    // 把笑话交给大模型进行评分
    PromptTemplate promptTemplate = new PromptTemplate("你是一个笑话评分专家，能 够对笑话进行评分，基于效果的搞笑程度给出0到10分的打分。然后基于评分结果进行评价。如果大于等于3分 评价:优秀 否则评价:不够优秀\n" +
      "要求结果只返回最后的评价，不要其他内容。" +
      "要求只返回评分的结果不要返回其他信息。要评分的笑话：:{joke}");
    promptTemplate.add("joke", joke);
    String result = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    // 将评价放入State
    return Map.of("result", result.trim());
  }
}

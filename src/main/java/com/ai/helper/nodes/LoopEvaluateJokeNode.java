package com.ai.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.util.Map;

public class LoopEvaluateJokeNode implements NodeAction {
  private final ChatClient chatClient;
  private final Integer targetScore;
  private final Integer maxLoopCount;

  public LoopEvaluateJokeNode(ChatClient chatClient, Integer targetScore, Integer maxLoopCount) {
    this.chatClient = chatClient;
    this.targetScore = targetScore;
    this.maxLoopCount = maxLoopCount;
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    Integer loopCount = state.value("loopCount", 0);
    System.out.println("评价Joke次数：" + loopCount);
    // 从State中获取需要评估的笑话
    String joke = state.value("joke", "");
    // 把笑话交给大模型进行评分
    PromptTemplate promptTemplate = new PromptTemplate("你是一个笑话评分专家，能 够对笑话进行评分，基于效果的搞笑程度给出0到10分的打分。然后基于评分结果进行评价" +
      "要求结果只返回最后的评分，不要其他内容。" +
      "要评分的笑话：:{joke}");
    promptTemplate.add("joke", joke);
    String result = this.chatClient.prompt().user(promptTemplate.render()).call().content();

    int score = Integer.parseInt(result);
    if (score >= targetScore || loopCount >= maxLoopCount) {
      result = "break";
    } else {
      result = "continue";
    }
    loopCount++;

    // 将评价放入State
    return Map.of("result", result, "loopCount", loopCount);
  }
}

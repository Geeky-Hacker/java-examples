package com.geekyhacker.springaiagent;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;

public final class WeatherAdvisor {

    private WeatherAdvisor() {
    }

    public static Agent<String, Boolean> create(ChatModel chatModel, WeatherTools weatherTools) {
        Agent<String, String> assistant = ModelGraphAgent
                .builder(ToolCallLoop.create(), chatModel)
                .tools(weatherTools)
                .build();

        Node<String, String> buildQuestion = AgentNodes.builder("buildQuestion")
                .inputType(String.class)
                .outputType(String.class)
                .action(city -> "Should I take an umbrella in " + city + "?")
                .build();

        Node<String, String> ask = AgentNodes.subAgent("assistant", assistant);

        Node<String, Boolean> decide = AgentNodes.builder("decide")
                .inputType(String.class)
                .outputType(Boolean.class)
                .action(answer -> answer.toLowerCase().contains("umbrella"))
                .build();

        Graph<String, Boolean> graph = Graph.sequence(buildQuestion).then(ask).then(decide).build();
        return GraphAgent.builder(graph).build();
    }
}

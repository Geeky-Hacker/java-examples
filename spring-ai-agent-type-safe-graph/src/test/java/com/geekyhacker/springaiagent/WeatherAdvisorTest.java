package com.geekyhacker.springaiagent;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.test.ScriptedChatModel;
import org.springframework.ai.chat.client.ChatClient;

class WeatherAdvisorTest {

    @Test
    void graphCallsToolAndReturnsTypedAnswer() {
        ScriptedChatModel chatModel = new ScriptedChatModel()
                .replyWithToolCall("getWeather", "{\"city\":\"Paris\"}")
                .reply("Rain expected in Paris, take an umbrella");
        WeatherTools weatherTools = new WeatherTools();

        Agent<String, Boolean> advisor = WeatherAdvisor.create(chatModel, weatherTools);

        assertThat(advisor.result("Paris").output()).isTrue();
        assertThat(weatherTools.invocations).hasValue(1);
    }

    @Test
    void chatClientAgentWrapsPlainChatClient() {
        ScriptedChatModel chatModel = new ScriptedChatModel().reply("Hello!");
        Agent<String, String> agent = ChatClientAgent.of(ChatClient.create(chatModel));

        assertThat(agent.result("Hi").output()).isEqualTo("Hello!");
    }
}

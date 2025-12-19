package com.siddhant.springAICode;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class MovieController {

    private final ChatClient chatClient;

    public MovieController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("movies")
    public List<String> getMovies(@RequestParam String name){

        List<String> movies = chatClient.prompt()
                .user(userSpec -> userSpec.text("List top 5 movies of {name}").param("name",name))
                .call()
                .entity(new ListOutputConverter(new DefaultConversionService()));
        return movies;
    }

    @GetMapping("/movie")
    public Movie getMovie(@RequestParam String name){
//        Method 1: When yu are not specifying the format explicitly, Spring AI automatically adds the format
//        Movie movie = chatClient.prompt()
//                .user(userSpec-> userSpec.text("Get me the best movies of {name}").param("name",name))
//                .call()
//                .entity(new BeanOutputConverter<Movie>(Movie.class));
//        return movie;

//        Method 2: Explicitly specify the format
        BeanOutputConverter<Movie> outputConverter = new BeanOutputConverter<>(Movie.class);

        String format = outputConverter.getFormat();  // generate expected format

        Movie movie = chatClient.prompt()
                .user(userSpec -> userSpec
                        .text("Get me the best movie of {name} in {format}")
                        .param("name", name)
                        .param("format", format))
                .call()
                .entity(outputConverter);  // reuse same converter instance

        return movie;
    }

    @GetMapping("/moviesList")
    public List<Movie> getMoviesList(@RequestParam String name){

        BeanOutputConverter<List<Movie>> outputConverter = new BeanOutputConverter<>(
                new ParameterizedTypeReference<List<Movie>>(){}
        );

        String format = outputConverter.getFormat();  // generate expected format

        List<Movie> movies = chatClient.prompt()
                .user(userSpec -> userSpec
                        .text("Get me the top 5 best movies of {name} in {format}")
                        .param("name", name)
                        .param("format", format))
                .call()
                .entity(outputConverter);  // reuse same converter instance

        return movies;
    }
}

package com.intership.project.movie_service.Configuration;

import com.intership.project.movie_service.model.Movie;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class MovieProcessor implements ItemProcessor<Movie,Movie> {
    @Override
    public Movie process(Movie item) throws Exception {
        return item;
    }
}

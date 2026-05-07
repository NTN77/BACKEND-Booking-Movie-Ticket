package com.intership.project.movie_service.Repository;

import com.intership.project.movie_service.model.Movie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MovieRepo extends JpaRepository<Movie,Long> {
    @Query("SELECT m FROM Movie m WHERE m.id =:id AND m.status = true")
    Movie findMovieById(@Param("id") Long id);
    @Query(value = "SELECT case when count(m) > 0 then true else false end FROM Movie m WHERE m.name =:name AND m.status = true")
    boolean existsMovieByName(@Param("name") String name);
    @Query(value = "SELECT case when count(m) > 0 then true else false end FROM Movie m WHERE m.id =:id AND m.status = true")
    boolean existsMovieById(@Param("id") Long id);

    @Query("SELECT m FROM Movie m WHERE m.status = true")
    public List<Movie> findAllMovie();

    @Transactional
    @Modifying
    @Query("UPDATE Movie m SET m.status = false WHERE m.id =:idMovie")
    int deleteMovie(@Param("idMovie") Long idMovie);

    @Query("SELECT m FROM Movie m WHERE m.status = true AND m.kind LIKE CONCAT('%', :kind, '%')")
    List<Movie> findMoviesByKind(@Param("kind") String kind);

}

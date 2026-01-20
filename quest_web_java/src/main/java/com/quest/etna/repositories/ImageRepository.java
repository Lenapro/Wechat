package com.quest.etna.repositories;

import com.quest.etna.model.Image;
import com.quest.etna.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImageRepository extends JpaRepository<Image, Integer> {
    List<Image> findByUser(User user);
    List<Image> findByUserId(Integer userId);
    Optional<Image> findByName(String name);
}

package com.quest.etna.repositories;

import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Integer> {
    List<Address> findByUser(User user);
    List<Address> findByCity(String city);
    List<Address> findByCountry(String country);
    List<Address> findByPostalCode(String postalCode);
}
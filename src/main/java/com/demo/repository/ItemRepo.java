package com.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.entity.Items;

public interface ItemRepo extends JpaRepository<Items, Integer>{

	
}

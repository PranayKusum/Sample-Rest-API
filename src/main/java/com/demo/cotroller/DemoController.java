package com.demo.cotroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.demo.entity.Items;
import com.demo.service.ItemService;

import jakarta.validation.Valid;

@RestController
public class DemoController {
	
	@Autowired
	private ItemService ser;

	@GetMapping("/order/{id}")
	public ResponseEntity<Items> getDetails(@PathVariable Integer id){
		System.out.println(id);
		return ResponseEntity.ok(ser.getDetails(id));
	}
	
	@PostMapping("/items")
	public String insertDetails(@Valid @RequestBody Items item) {
		return ser.insertItems(item);
	}
}
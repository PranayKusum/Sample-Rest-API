package com.demo.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.entity.Items;
import com.demo.exception.ItemNotFoundException;
import com.demo.repository.ItemRepo;

@Service
public class ItemService {

	@Autowired
	private ItemRepo repo;
	
	public Items getDetails(Integer id) {
		
		Optional<Items> it=repo.findById(id);
//		System.out.println(id+" "+it.get());
		Items item = repo.findById(id)
				.orElseThrow(()->new ItemNotFoundException("Item not found with id: " + id));
		
//		System.out.println(it);
//		if(it.get()!=null) {
//			
//			System.out.println("fetch :"+item);
//			return item;
//		}else {
//			System.out.println("No items are there with this id");
//		}
		return item;
	}


	public String insertItems(Items item) {
		Items itm = repo.save(item);
		if(itm.getName()!=null) {
			return "Inserted Successfully";
		}else {
			return "Insertion Failed";
		}
	}
}
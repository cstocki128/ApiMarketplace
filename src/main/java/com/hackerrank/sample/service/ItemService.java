package com.hackerrank.sample.service;

import com.hackerrank.sample.model.Item;

import java.util.List;

public interface ItemService {
    void deleteAllModels();
    void deleteModelById(Long id);

    void createModel(Item item);

    Item getModelById(Long id);

    List<Item> getAllModels();
}

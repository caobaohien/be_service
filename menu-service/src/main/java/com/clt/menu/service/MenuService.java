package com.clt.menu.service;

import com.clt.menu.repository.MenuRepository;
import com.clt.menu.repository.MenuRepository.ButtonRow;
import com.clt.menu.repository.MenuRepository.MenuRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    public record MenuNode(MenuRow menu, List<ButtonRow> buttons) {}

    private final MenuRepository repository;

    /** Active menus depth-first, each with the buttons enabled for it. */
    public List<MenuNode> getMenuTree() {
        List<MenuRow> menus = repository.findActiveTree();
        if (menus.isEmpty()) {
            return List.of();
        }
        Map<Integer, List<ButtonRow>> buttons = repository
                .findButtonsByMenuIds(menus.stream().map(MenuRow::getId).toList()).stream()
                .collect(Collectors.groupingBy(ButtonRow::getMenuId));
        return menus.stream().map(m -> new MenuNode(m, buttons.getOrDefault(m.getId(), List.of()))).toList();
    }
}

package com.example.crm.controller;

import com.example.crm.dto.ContactsDto;
import com.example.crm.response.Result;
import com.example.crm.service.ContactsService;
import com.example.crm.vo.ContactsVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactsController {

    private final ContactsService contactsService;

    @GetMapping
    public Result<List<ContactsVo>> list(@RequestParam(required = false) Integer customerId) {
        List<ContactsVo> data = (customerId != null)
                ? contactsService.findByCustomerId(customerId)
                : contactsService.findAll();
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<ContactsVo> get(@PathVariable Integer id) {
        return Result.success(contactsService.findById(id));
    }

    @PostMapping
    public Result<ContactsVo> create(@Valid @RequestBody ContactsDto dto) {
        return Result.success("创建成功", contactsService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<ContactsVo> update(@PathVariable Integer id, @Valid @RequestBody ContactsDto dto) {
        return Result.success("更新成功", contactsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        contactsService.delete(id);
        return Result.success("删除成功", null);
    }
}

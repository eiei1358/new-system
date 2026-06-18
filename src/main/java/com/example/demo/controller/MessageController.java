package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Users;
import com.example.demo.service.MessageService;
import com.example.demo.support.LoginUserProvider;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;
    private final LoginUserProvider loginUserProvider;

    public MessageController(MessageService messageService,
                             LoginUserProvider loginUserProvider) {
        this.messageService = messageService;
        this.loginUserProvider = loginUserProvider;
    }

    @GetMapping
    public String showMessages(Model model, HttpSession session) {
        Users loginUser = loginUserProvider.getCurrentUser(session);
        Integer loginUserId = loginUser.getUser_id();

        model.addAttribute("loginUser", loginUser);
        model.addAttribute("messages", messageService.findMessageList(loginUserId));

        return "messages/list";
    }

    @GetMapping("/{id}")
    public String showMessageDetail(@PathVariable Integer id,
                                    Model model,
                                    HttpSession session) {
        Users loginUser = loginUserProvider.getCurrentUser(session);
        Integer loginUserId = loginUser.getUser_id();

        model.addAttribute("loginUser", loginUser);
        model.addAttribute("messageRoomId", id);
        model.addAttribute("messageDetails",
                messageService.findMessageDetails(id, loginUserId));

        return "messages/detail";
    }

    @PostMapping("/{id}/send")
    public String sendMessage(@PathVariable Integer id,
                              @RequestParam String content,
                              HttpSession session,
                              org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        Users loginUser = loginUserProvider.getCurrentUser(session);
        Integer loginUserId = loginUser.getUser_id();

        try {
            messageService.sendMessage(id, loginUserId, content);
        } catch (IllegalArgumentException e) {
            // NGキーワードを含む等で送信できなかった場合は、エラーを画面へ戻す
            ra.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/messages/" + id;
    }
}

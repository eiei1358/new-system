package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AdminMonitorService;

/**
 * 不適切コンテンツ監視コントローラー（/admin/monitor）。
 * <p>
 * NGキーワードによる物品・メッセージの曖昧検索、確認、削除を提供する。
 * 対象ユーザーの利用制限は社員管理（/admin/users/&#123;id&#125;/restrict）へ委譲する。
 * </p>
 *
 * @author 管理者統合担当
 */
@Controller
public class AdminMonitorController {

	private final AdminMonitorService adminMonitorService;

	public AdminMonitorController(AdminMonitorService adminMonitorService) {
		this.adminMonitorService = adminMonitorService;
	}

	/** 監視トップ（物品・メッセージの不適切候補をまとめて表示）。 */
	@GetMapping("/admin/monitor")
	public String monitor(Model model) {
		model.addAttribute("items", adminMonitorService.findFlaggedItems());
		model.addAttribute("messages", adminMonitorService.findFlaggedMessages());
		return "admin/monitor";
	}

	/** 不適切候補の物品一覧。 */
	@GetMapping("/admin/monitor/items")
	public String items(Model model) {
		model.addAttribute("items", adminMonitorService.findFlaggedItems());
		return "admin/monitor_items";
	}

	/** 不適切候補のメッセージ一覧。 */
	@GetMapping("/admin/monitor/messages")
	public String messages(Model model) {
		model.addAttribute("messages", adminMonitorService.findFlaggedMessages());
		return "admin/monitor_messages";
	}

	/** 物品詳細。 */
	@GetMapping("/admin/monitor/items/{id}")
	public String itemDetail(@PathVariable Integer id, Model model) {
		model.addAttribute("item", adminMonitorService.findItem(id));
		return "admin/monitor_item_detail";
	}

	/** メッセージ詳細。 */
	@GetMapping("/admin/monitor/messages/{id}")
	public String messageDetail(@PathVariable Integer id, Model model) {
		model.addAttribute("message", adminMonitorService.findMessage(id));
		return "admin/monitor_message_detail";
	}

	/** 物品削除。 */
	@PostMapping("/admin/monitor/items/{id}/delete")
	public String deleteItem(@PathVariable Integer id, RedirectAttributes ra) {
		adminMonitorService.deleteItem(id);
		ra.addFlashAttribute("message", "不適切な物品を削除しました。");
		return "redirect:/admin/monitor";
	}

	/** メッセージ削除。 */
	@PostMapping("/admin/monitor/messages/{id}/delete")
	public String deleteMessage(@PathVariable Integer id, RedirectAttributes ra) {
		adminMonitorService.deleteMessage(id);
		ra.addFlashAttribute("message", "不適切なメッセージを削除しました。");
		return "redirect:/admin/monitor";
	}
}

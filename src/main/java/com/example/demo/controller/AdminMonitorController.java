package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

	/**
	 * 監視トップ。
	 * <p>keyword 指定時は任意キーワードの曖昧検索、未指定時は登録NGキーワードによる抽出。</p>
	 */
	@GetMapping("/admin/monitor")
	public String monitor(@RequestParam(required = false) String keyword, Model model) {
		model.addAttribute("items", adminMonitorService.searchItemsByKeyword(keyword));
		model.addAttribute("messages", adminMonitorService.searchMessagesByKeyword(keyword));
		model.addAttribute("keyword", keyword);
		return "admin/monitor";
	}

	/** 不適切候補の物品一覧（keyword 指定で曖昧検索）。 */
	@GetMapping("/admin/monitor/items")
	public String items(@RequestParam(required = false) String keyword, Model model) {
		model.addAttribute("items", adminMonitorService.searchItemsByKeyword(keyword));
		model.addAttribute("keyword", keyword);
		return "admin/monitor_items";
	}

	/** 不適切候補のメッセージ一覧（keyword 指定で曖昧検索）。 */
	@GetMapping("/admin/monitor/messages")
	public String messages(@RequestParam(required = false) String keyword, Model model) {
		model.addAttribute("messages", adminMonitorService.searchMessagesByKeyword(keyword));
		model.addAttribute("keyword", keyword);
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

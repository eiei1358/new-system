package com.example.demo.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Users;
import com.example.demo.repository.UsersRepository;

/**
 * 社員情報管理サービス（/admin/users）。
 * <p>
 * 既存の共有エンティティ {@link Users}（snake_case・item-101 担当作成）と
 * 既存 {@link UsersRepository} を利用する。重複エンティティ／リポジトリは作成しない。
 * </p>
 * <p>
 * パスワードは必ず {@link TemporaryPasswordService} 経由でランダム生成＋暗号化する
 * （固定パスワード {@code "pass"} の使用は禁止）。
 * </p>
 *
 * @author 管理者統合担当
 */
@Service
public class AdminUserService {

	/** 状態：有効（0） */
	public static final int STATUS_ACTIVE = 0;
	/** 状態：無効（1。アカウント無効化／利用制限で status 列を共用） */
	public static final int STATUS_INACTIVE = 1;

	private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);

	private final UsersRepository usersRepository;
	private final TemporaryPasswordService temporaryPasswordService;
	private final MailService mailService;

	public AdminUserService(UsersRepository usersRepository,
			TemporaryPasswordService temporaryPasswordService,
			MailService mailService) {
		this.usersRepository = usersRepository;
		this.temporaryPasswordService = temporaryPasswordService;
		this.mailService = mailService;
	}

	/** 社員一覧。 */
	public List<Users> findAll() {
		return usersRepository.findAll();
	}

	/** 1件取得。 */
	public Users findById(Integer id) {
		return usersRepository.findById(id).orElseThrow();
	}

	/**
	 * 社員を新規登録する。仮パスワードをランダム生成・暗号化して保存し、メール通知する。
	 *
	 * @return 発行した平文の仮パスワード（画面表示用）
	 */
	public String create(String name, String email, Integer role, String department) {
		String tempPassword = temporaryPasswordService.generate();

		LocalDateTime now = LocalDateTime.now();

		Users user = new Users();
		// user_id は自動採番されない（社員番号）。現在の最大値+1で採番する。
		user.setUser_id(usersRepository.findMaxUserId() + 1);
		user.setName(name);
		user.setEmail(email);
		user.setPassword(temporaryPasswordService.encode(tempPassword));
		user.setRole(role);
		user.setDepartment(department);
		user.setStatus(STATUS_ACTIVE);
		user.setCreated_at(now);
		user.setIcon_url(null);
		user.setLogin_at(now); // login_at は NOT NULL
		user.setTemporary_password(true);
		user.setLast_password_change(now);
		user.setLogin_fail_count(0); // login_fail_count は NOT NULL

		usersRepository.save(user);

		notifyTemporaryPassword(email, name, tempPassword);
		return tempPassword;
	}

	/**
	 * CSV用：社員番号（user_id）を指定して社員を新規登録する。
	 * 仮パスワードをランダム生成・暗号化して保存し、メール通知する。
	 *
	 * @return 発行した平文の仮パスワード
	 */
	public String create(Integer userId, String name, String email, Integer role, String department) {
		String tempPassword = temporaryPasswordService.generate();
		LocalDateTime now = LocalDateTime.now();

		Users user = new Users();
		user.setUser_id(userId);
		user.setName(name);
		user.setEmail(email);
		user.setPassword(temporaryPasswordService.encode(tempPassword));
		user.setRole(role);
		user.setDepartment(department);
		user.setStatus(STATUS_ACTIVE);
		user.setCreated_at(now);
		user.setIcon_url(null);
		user.setLogin_at(now);
		user.setTemporary_password(true);
		user.setLast_password_change(now);
		user.setLogin_fail_count(0);

		usersRepository.save(user);

		notifyTemporaryPassword(email, name, tempPassword);
		return tempPassword;
	}

	/** user_id の存在確認。 */
	public boolean existsByUserId(Integer userId) {
		return usersRepository.existsById(userId);
	}

	/** 社員情報を更新する（パスワードは変更しない）。 */
	public void update(Integer id, String name, String email,
			Integer role, String department, Integer status) {
		Users user = findById(id);
		user.setName(name);
		user.setEmail(email);
		user.setRole(role);
		user.setDepartment(department);
		user.setStatus(status);
		usersRepository.save(user);
	}

	/** 社員を削除する。 */
	public void delete(Integer id) {
		usersRepository.deleteById(id);
	}

	/**
	 * パスワードをリセットする（要件 UC003/702）。
	 * <ul>
	 *   <li>ランダムな仮パスワードを生成し、暗号化して保存</li>
	 *   <li>temporary_password を true に</li>
	 *   <li>password_updated_at を現在日時に</li>
	 *   <li>status を「有効」に戻す（アカウント無効化の解除を兼ねる）</li>
	 * </ul>
	 *
	 * @return 発行した平文の仮パスワード（画面表示用）
	 */
	public String resetPassword(Integer id) {
		Users user = findById(id);

		String tempPassword = temporaryPasswordService.generate();
		user.setPassword(temporaryPasswordService.encode(tempPassword));
		user.setTemporary_password(true);
		user.setLast_password_change(LocalDateTime.now());
		user.setStatus(STATUS_ACTIVE);
		user.setLogin_fail_count(0); // 無効化解除に伴いログイン失敗回数もリセット

		usersRepository.save(user);

		notifyTemporaryPassword(user.getEmail(), user.getName(), tempPassword);
		return tempPassword;
	}

	/**
	 * 仮パスワードのメール通知。
	 * <p>
	 * メール基盤（SMTP）が未設定／到達不能でも管理者操作（登録・リセット）を失敗させないよう、
	 * 送信失敗は警告ログに記録して処理を継続する（要件「メール未実装時はログ出力で代替」）。
	 * </p>
	 */
	private void notifyTemporaryPassword(String email, String name, String tempPassword) {
		try {
			mailService.sendTemporaryPasswordMail(email, name, tempPassword);
		} catch (MailException e) {
			// TODO: メール基盤の整備後はリトライ／通知キュー等に置き換える。
			log.warn("仮パスワード通知メールの送信に失敗しました（処理は継続します）: to={}", email, e);
		}
	}

	/** 利用制限（status を「無効」にする）。 */
	public void restrict(Integer id) {
		Users user = findById(id);
		user.setStatus(STATUS_INACTIVE);
		usersRepository.save(user);
	}

	/** 利用制限解除（status を「有効」に戻す）。 */
	public void unrestrict(Integer id) {
		Users user = findById(id);
		user.setStatus(STATUS_ACTIVE);
		usersRepository.save(user);
	}

	public int importCsv(MultipartFile file) {
		int count = 0;

		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

			String line;
			boolean firstLine = true;

			while ((line = reader.readLine()) != null) {

				if (firstLine) {
					firstLine = false;
					continue;
				}

				if (line.isBlank()) {
					continue;
				}

				String[] cols = line.split(",");

				if (cols.length < 4) {
					continue;
				}

				// CSV形式： user_id, name, department, email
				Integer userId;
				try {
					userId = Integer.parseInt(cols[0].trim());
				} catch (NumberFormatException e) {
					continue; // 社員番号が数値でない行はスキップ
				}
				String name = cols[1].trim();
				String department = cols[2].trim();
				String email = cols[3].trim();

				// 社員番号・メールの重複はスキップ
				if (existsByUserId(userId)) {
					continue;
				}
				if (usersRepository.findByEmail(email).isPresent()) {
					continue;
				}

				// CSVの社員番号をそのまま user_id として登録（role=0:社員）
				create(userId, name, email, 0, department);

				count++;
			}

		} catch (Exception e) {
			throw new RuntimeException("CSV登録に失敗しました", e);
		}

		return count;
	}
}

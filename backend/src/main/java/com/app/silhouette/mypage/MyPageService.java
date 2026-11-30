package com.app.silhouette.mypage;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.silhouette.commons.AuthMemberDTO;
import com.app.silhouette.commons.AuthMemberService;
import com.app.silhouette.members.PhoneAuthService;
import com.app.silhouette.utils.SHA512;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.Storage;

@Service
public class MyPageService {

	// 회원가입(signup.jsx)과 같은 규칙
	private static final Pattern NICKNAME = Pattern.compile("^[a-zA-Z0-9가-힣]{2,20}$");
	private static final Pattern PHONE = Pattern.compile("^\\d{3}-\\d{3,4}-\\d{4}$");
	private static final Pattern EMAIL = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
	private static final String NO_DETAIL = "상세주소 없음";   // 회원가입과 같은 기본값 (ADDRESS2는 NOT NULL)

	private final MyPageDAO myPageDAO;
	private final AuthMemberService authMemberService;
	private final PhoneAuthService phoneAuthService;
	private final Storage storage;

	@Value("${gcp.bucket:}")
	private String bucket;

	public MyPageService(MyPageDAO myPageDAO, AuthMemberService authMemberService,
			PhoneAuthService phoneAuthService, Storage storage) {
		this.myPageDAO = myPageDAO;
		this.authMemberService = authMemberService;
		this.phoneAuthService = phoneAuthService;
		this.storage = storage;
	}

	// 서버 시작 시 이미 탈퇴(WITHDRAWN) 처리된 회원의 잔존 게시글·댓글·외모 테스트 데이터 정리
	@EventListener(ApplicationReadyEvent.class)
	@Transactional
	public void cleanupExistingWithdrawnMembersData() {
		try {
			List<Long> withdrawnSeqs = myPageDAO.selectWithdrawnMemberSeqs();
			if (withdrawnSeqs == null || withdrawnSeqs.isEmpty()) {
				return;
			}
			for (Long seq : withdrawnSeqs) {
				if (seq != null) {
					deleteMemberBoardAndBeautyTestData(seq);
				}
			}
		} catch (Exception ignored) {
			// 초기 구동 시 DB 상황에 따라 실패하더라도 서버 기동에는 영향을 주지 않음
		}
	}

	// 내 기본 정보
	public MyPageDTO getMyInfo(String authorization) {
		AuthMemberDTO me = authMemberService.loginMember(authorization);
		return myPageDAO.selectMyInfo(me.getMemberSeq());
	}

	// 닉네임 사용 가능 여부 (형식이 틀리면 IllegalArgumentException)
	public Map<String, Object> checkNickname(String authorization, String nickname) {
		AuthMemberDTO me = authMemberService.loginMember(authorization);
		String value = nickname == null ? "" : nickname.trim();
		if (!NICKNAME.matcher(value).matches()) {
			throw new IllegalArgumentException("닉네임은 영문, 숫자, 한글로 2~20자리 입력해 주세요.");
		}
		if (value.toLowerCase().contains("admin") || value.contains("관리자")) {
			throw new IllegalArgumentException("닉네임에 'admin' 또는 '관리자'는 포함할 수 없습니다.");
		}
		boolean available = myPageDAO.countNickname(me.getMemberSeq(), value) == 0;
		return Map.of("available", available);
	}

	// 기본 정보 수정 (닉네임 · 휴대전화 · 이메일 · 주소만)
	@Transactional
	public MyPageDTO updateMyInfo(String authorization, MyPageDTO input) {
		AuthMemberDTO me = authMemberService.loginMember(authorization);
		Long memberSeq = me.getMemberSeq();

		String nickname = trim(input.getNickname());
		String phone = trim(input.getPhone());
		String email = trim(input.getEmail());
		String zipcode = trim(input.getZipcode());
		String address1 = trim(input.getAddress1());
		String address2 = trim(input.getAddress2());

		if (!NICKNAME.matcher(nickname).matches()) {
			throw new IllegalArgumentException("닉네임은 영문, 숫자, 한글로 2~20자리 입력해 주세요.");
		}
		if (nickname.toLowerCase().contains("admin") || nickname.contains("관리자")) {
			throw new IllegalArgumentException("닉네임에 'admin' 또는 '관리자'는 포함할 수 없습니다.");
		}
		if (!PHONE.matcher(phone).matches()) {
			throw new IllegalArgumentException("핸드폰 번호를 010-XXXX-XXXX 양식으로 입력해 주세요.");
		}
		if (!EMAIL.matcher(email).matches()) {
			throw new IllegalArgumentException("올바른 이메일 양식을 입력해 주세요.");
		}
		if (zipcode.isEmpty() || address1.isEmpty()) {
			throw new IllegalArgumentException("우편번호 검색을 통해 주소를 입력해 주세요.");
		}
		if (myPageDAO.countNickname(memberSeq, nickname) > 0) {
			throw new IllegalStateException("이미 사용 중인 닉네임입니다.");
		}

		// 바꿀 수 있는 값만 새 DTO에 담음 (화면에서 아이디 · 이름 등을 보내도 무시됨)
		MyPageDTO dto = new MyPageDTO();
		dto.setMemberSeq(memberSeq);
		dto.setNickname(nickname);
		dto.setPhone(phone);
		dto.setEmail(email);
		dto.setZipcode(zipcode);
		dto.setAddress1(address1);
		dto.setAddress2(address2.isEmpty() ? NO_DETAIL : address2);

		myPageDAO.updateMyInfo(dto);
		return myPageDAO.selectMyInfo(memberSeq);   // 바뀐 정보를 다시 보내줌
	}

	// 회원 탈퇴 (토큰으로 로그인 회원 검증 + 비밀번호 확인 후 게시글·댓글·외모 테스트 전체 삭제)
	@Transactional
	public void withdrawMember(String authorization, String rawPassword) throws Exception {
		AuthMemberDTO me = authMemberService.loginMember(authorization);
		Long memberSeq = me.getMemberSeq();

		String password = trim(rawPassword);
		if (password.isEmpty()) {
			throw new IllegalArgumentException("본인 확인 비밀번호를 입력해 주세요.");
		}

		String encryptedPw = SHA512.encrypt(password);
		if (myPageDAO.checkPassword(memberSeq, encryptedPw) == 0) {
			throw new IllegalArgumentException("본인 확인 비밀번호가 일치하지 않습니다.");
		}

		// 탈퇴 회원의 게시글·댓글·대댓글·추천·북마크·첨부파일·QnA·AI 외모 테스트 결과 전체 삭제
		deleteMemberBoardAndBeautyTestData(memberSeq);

		// 회원 상태를 WITHDRAWN으로 변경
		myPageDAO.withdrawMember(memberSeq);
	}

	// 특정 회원의 게시글·댓글·대댓글·추천·북마크·첨부파일·QnA·AI 외모 테스트 데이터 일괄 삭제
	@Transactional
	public void deleteMemberBoardAndBeautyTestData(Long memberSeq) {
		// 1. 탈퇴 회원 게시글에 첨부된 GCS 파일 저장명 미리 조회
		List<String> storedNames = myPageDAO.selectPostFileStoredNamesByMember(memberSeq);

		// 2. 탈퇴 회원이 작성한 댓글에 달린 다른 회원의 대댓글 먼저 삭제 (자기 참조 FK 제약 방지)
		myPageDAO.deleteChildCommentsOfMemberComments(memberSeq);

		// 3. 탈퇴 회원의 게시글에 달린 모든 대댓글 먼저 삭제 (자기 참조 FK 제약 방지)
		myPageDAO.deleteChildCommentsOnMemberPosts(memberSeq);

		// 4. 탈퇴 회원의 게시글에 달린 모든 부모 댓글 삭제
		myPageDAO.deleteCommentsOnMemberPosts(memberSeq);

		// 5. 탈퇴 회원이 다른 게시글에 작성한 댓글·대댓글 삭제
		myPageDAO.deleteCommentsByMember(memberSeq);

		// 6. 탈퇴 회원의 게시글에 달린 추천(좋아요) 및 탈퇴 회원이 누른 추천 삭제
		myPageDAO.deleteRecommendsOnMemberPosts(memberSeq);
		myPageDAO.deleteRecommendsByMember(memberSeq);

		// 7. 탈퇴 회원의 게시글에 대한 북마크 및 탈퇴 회원이 저장한 북마크 삭제
		myPageDAO.deleteBookmarksOnMemberPosts(memberSeq);
		myPageDAO.deleteBookmarksByMember(memberSeq);

		// 8. 탈퇴 회원의 게시글 첨부파일(DB) 삭제
		myPageDAO.deletePostFilesOnMemberPosts(memberSeq);

		// 9. 탈퇴 회원이 작성한 모든 게시글(자유/익명) 삭제
		myPageDAO.deletePostsByMember(memberSeq);

		// 10. 남은 게시글들의 댓글 수·추천 수 정합성 재계산
		myPageDAO.recountAllPostCounts();

		// 11. 탈퇴 회원이 작성한 1:1 QnA 답변 및 QnA 질문 삭제
		myPageDAO.deleteQnaAnswersOnMemberQna(memberSeq);
		myPageDAO.deleteQnaByMember(memberSeq);

		// 12. 탈퇴 회원의 AI 외모 등급 테스트 결과(점수·등급 등 모든 기록) 삭제
		myPageDAO.deleteBeautyTestsByMember(memberSeq);

		// 13. GCS 버킷에 저장된 게시글 첨부파일 삭제 (실패해도 DB 트랜잭션은 유지)
		if (storedNames != null && !storedNames.isEmpty() && storage != null && bucket != null && !bucket.isBlank()) {
			for (String storedName : storedNames) {
				if (storedName == null || storedName.isBlank()) continue;
				try {
					storage.delete(BlobId.of(bucket, storedName));
				} catch (Exception ignored) {
				}
			}
		}
	}

	private String trim(String value) {
		return value == null ? "" : value.trim();
	}
}
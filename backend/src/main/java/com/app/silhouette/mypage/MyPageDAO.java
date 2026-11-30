package com.app.silhouette.mypage;

import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MyPageDAO {

	private final SqlSessionTemplate mybatis;

	public MyPageDAO(SqlSessionTemplate mybatis) {
		this.mybatis = mybatis;
	}

	public MyPageDTO selectMyInfo(Long memberSeq) {
		return mybatis.selectOne("MyPage.selectMyInfo", memberSeq);
	}

	public int countNickname(Long memberSeq, String nickname) {
		return mybatis.selectOne("MyPage.countNickname", Map.of("memberSeq", memberSeq, "nickname", nickname));
	}

	public int updateMyInfo(MyPageDTO dto) {
		return mybatis.update("MyPage.updateMyInfo", dto);
	}

	public int checkPassword(Long memberSeq, String encryptedPassword) {
		return mybatis.selectOne("MyPage.checkPassword", Map.of("memberSeq", memberSeq, "password", encryptedPassword));
	}

	public int withdrawMember(Long memberSeq) {
		return mybatis.update("MyPage.withdrawMember", memberSeq);
	}

	public List<String> selectPostFileStoredNamesByMember(Long memberSeq) {
		return mybatis.selectList("MyPage.selectPostFileStoredNamesByMember", memberSeq);
	}

	public int deleteChildCommentsOfMemberComments(Long memberSeq) {
		return mybatis.delete("MyPage.deleteChildCommentsOfMemberComments", memberSeq);
	}

	public int deleteChildCommentsOnMemberPosts(Long memberSeq) {
		return mybatis.delete("MyPage.deleteChildCommentsOnMemberPosts", memberSeq);
	}

	public int deleteCommentsOnMemberPosts(Long memberSeq) {
		return mybatis.delete("MyPage.deleteCommentsOnMemberPosts", memberSeq);
	}

	public int deleteCommentsByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deleteCommentsByMember", memberSeq);
	}

	public int deleteRecommendsOnMemberPosts(Long memberSeq) {
		return mybatis.delete("MyPage.deleteRecommendsOnMemberPosts", memberSeq);
	}

	public int deleteRecommendsByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deleteRecommendsByMember", memberSeq);
	}

	public int deleteBookmarksOnMemberPosts(Long memberSeq) {
		return mybatis.delete("MyPage.deleteBookmarksOnMemberPosts", memberSeq);
	}

	public int deleteBookmarksByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deleteBookmarksByMember", memberSeq);
	}

	public int deletePostFilesOnMemberPosts(Long memberSeq) {
		return mybatis.delete("MyPage.deletePostFilesOnMemberPosts", memberSeq);
	}

	public int deletePostsByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deletePostsByMember", memberSeq);
	}

	public int recountAllPostCounts() {
		return mybatis.update("MyPage.recountAllPostCounts");
	}

	public int deleteQnaAnswersOnMemberQna(Long memberSeq) {
		return mybatis.delete("MyPage.deleteQnaAnswersOnMemberQna", memberSeq);
	}

	public int deleteQnaByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deleteQnaByMember", memberSeq);
	}

	public int deleteBeautyTestsByMember(Long memberSeq) {
		return mybatis.delete("MyPage.deleteBeautyTestsByMember", memberSeq);
	}

	public List<Long> selectWithdrawnMemberSeqs() {
		return mybatis.selectList("MyPage.selectWithdrawnMemberSeqs");
	}
}
package com.app.silhouette.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoveValueTestResultService {
	
	private LoveValueTestResultDAO loveValueTestResultDao;
	
	public LoveValueTestResultService(LoveValueTestResultDAO loveValueTestResultDao) {
		this.loveValueTestResultDao = loveValueTestResultDao;
	}
	
	@Transactional
	public void saveLoveValueTestResult(String loginId, LoveValueTestResultDTO loveValueTestResultDto) {
		Long memberSeq = loveValueTestResultDao.selectMemberSeqByLoginId(loginId);
		if (memberSeq == null) {
			throw new IllegalArgumentException("존재하지 않거나 비활성화된 회원입니다.");
		}
		loveValueTestResultDto.setMemberSeq(memberSeq);
		loveValueTestResultDao.insertLoveValueTestResult(loveValueTestResultDto);
	}

	@Transactional 
	public void saveLoveValueTestResult(LoveValueTestResultDTO loveValueTestResultDto) {
		if(loveValueTestResultDto.getMemberSeq() == null) {
			throw new IllegalArgumentException("회원 번호가 누락되었습니다.");
		}
		loveValueTestResultDao.insertLoveValueTestResult(loveValueTestResultDto);
	}

	@Transactional(readOnly = true)
	public LoveValueTestResultDTO getLatestResult(String loginId) {
		Long memberSeq = loveValueTestResultDao.selectMemberSeqByLoginId(loginId);
		if (memberSeq == null) {
			throw new IllegalArgumentException("존재하지 않거나 비활성화된 회원입니다.");
		}
		return loveValueTestResultDao.selectLatestResultByMember(memberSeq);
	}

	@Transactional(readOnly = true)
	public LoveValueTestResultDTO getLatestResult(Long memberSeq) {
		return loveValueTestResultDao.selectLatestResultByMember(memberSeq);
	}
	
}

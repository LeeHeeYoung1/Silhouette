package com.app.silhouette.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MBTITestResultService {
	
	private MBTITestResultDAO mBTITestResultDao;
	
	public MBTITestResultService(MBTITestResultDAO mBTITestResultDao) {
		this.mBTITestResultDao = mBTITestResultDao;		 
	}
	
	@Transactional
	public void saveMBTITestResult(String loginId, MBTITestResultDTO mBTITestResultDto) {
		Long memberSeq = mBTITestResultDao.selectMemberSeqByLoginId(loginId);
		if (memberSeq == null) {
			throw new IllegalArgumentException("존재하지 않거나 비활성화된 회원입니다.");
		}
		mBTITestResultDto.setMemberSeq(memberSeq);
		mBTITestResultDao.insertMBTITestResult(mBTITestResultDto);
	}

	@Transactional
	public void saveMBTITestResult(MBTITestResultDTO mBTITestResultDto) {
		if(mBTITestResultDto.getMemberSeq() == null) {
			throw new IllegalArgumentException("회원 번호가 누락되었습니다.");
		}
		mBTITestResultDao.insertMBTITestResult(mBTITestResultDto);
	}

	@Transactional(readOnly = true)
	public MBTITestResultDTO getLatestResult(String loginId) {
		Long memberSeq = mBTITestResultDao.selectMemberSeqByLoginId(loginId);
		if (memberSeq == null) {
			throw new IllegalArgumentException("존재하지 않거나 비활성화된 회원입니다.");
		}
		return mBTITestResultDao.selectLatestResultByMember(memberSeq);
	}

	@Transactional(readOnly = true)
	public MBTITestResultDTO getLatestResult(Long memberSeq) {
		return mBTITestResultDao.selectLatestResultByMember(memberSeq);
	}
	
}

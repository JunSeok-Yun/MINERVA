"use client";

import React, { memo } from 'react';

const WaitingInfo = memo(function WaitingInfo() {
  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* 지원 브라우저 */}
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-lg font-semibold mb-4 flex items-center">
          <span className="text-blue-600 mr-2">🌐</span>
          지원 브라우저
        </h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {['Chrome', 'Edge', 'Firefox', 'Safari'].map(browser => (
            <div key={browser} className="flex items-center justify-center p-3 bg-gray-50 rounded border">
              <span className="font-medium">{browser}</span>
            </div>
          ))}
        </div>
        <p className="text-sm text-gray-600 mt-3">
          * 최신 버전의 브라우저 사용을 권장합니다.
        </p>
      </div>

      {/* 시험 규정 */}
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-lg font-semibold mb-4 flex items-center">
          <span className="text-red-600 mr-2">📋</span>
          시험 규정
        </h3>
        <ul className="space-y-2 text-gray-700">
          <li className="flex items-start">
            <span className="text-red-600 mr-2">•</span>
            <span>시험 중 페이지 이탈 또는 브라우저 종료 시 경고가 기록됩니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-red-600 mr-2">•</span>
            <span>제출 후에는 답안 수정이 불가능합니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-red-600 mr-2">•</span>
            <span>시험 시간이 종료되면 자동으로 제출됩니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-red-600 mr-2">•</span>
            <span>부정행위가 적발될 경우 시험 결과가 무효 처리됩니다.</span>
          </li>
        </ul>
      </div>

      {/* 안내사항 */}
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-lg font-semibold mb-4 flex items-center">
          <span className="text-green-600 mr-2">💡</span>
          안내사항
        </h3>
        <ul className="space-y-2 text-gray-700">
          <li className="flex items-start">
            <span className="text-green-600 mr-2">•</span>
            <span>답안은 30초마다 자동으로 임시 저장됩니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-green-600 mr-2">•</span>
            <span>문제 간 이동은 자유롭게 가능하며, 순서대로 풀지 않아도 됩니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-green-600 mr-2">•</span>
            <span>네트워크 연결 상태가 불안정한 경우 알림이 표시됩니다.</span>
          </li>
          <li className="flex items-start">
            <span className="text-green-600 mr-2">•</span>
            <span>시험 시작 전 환경 설정과 네트워크 연결을 확인해주세요.</span>
          </li>
        </ul>
      </div>

      {/* 준비사항 체크리스트 */}
      <div className="bg-blue-50 rounded-lg shadow p-6 border border-blue-200">
        <h3 className="text-lg font-semibold mb-4 flex items-center text-blue-800">
          <span className="mr-2">✓</span>
          시험 전 체크리스트
        </h3>
        <div className="space-y-2">
          {[
            '안정적인 네트워크 환경 확인',
            '브라우저 최신 버전 사용',
            '팝업 차단 해제',
            '충분한 배터리 또는 전원 연결',
            '조용한 시험 환경 확보',
          ].map((item, index) => (
            <div key={index} className="flex items-center text-gray-700">
              <span className="w-6 h-6 rounded-full bg-blue-600 text-white flex items-center justify-center text-sm mr-3">
                {index + 1}
              </span>
              <span>{item}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
});

export default WaitingInfo;

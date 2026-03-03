// 유튜브 ID 추출 정규식
function getYouTubeId(url) {
    if (!url) return null;
    const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|&v=)([^#&?]*).*/;
    const match = url.match(regExp);
    return (match && match[2].length === 11) ? match[2] : null;
}

// 1. 상세 보기 (클릭하면 실행)
function showDetail(id) {
    $.ajax({
        type: "get",
        url: "/board/api/" + id,
        dataType: "json",
        success: function(song) {
            // 상세 팝업 채우기
            $('#detailTitle').text(song.boardTitle);
            $('#detailArtist').text(song.boardWriter);
            $('#detailContents').text(song.boardContents);
            $('#detailHits').text(song.boardHits);
            const videoId = getYouTubeId(song.youtubeUrl);
            if (videoId) {
                $('#youtubeFrame').attr("src", "https://www.youtube.com/embed/" + videoId);
                $('#youtubeArea').show();
            } else {
                $('#youtubeArea').hide();
            }

            // ★ 중요: 수정 버튼을 눌렀을 때 페이지 이동이 아니라 'switchToEdit' 함수 실행!
            $('#btnEditMode').off('click').on('click', function() {
                switchToEdit(song.id);
            });
            $('#btnDelete').attr("href", "/board/delete/" + song.id);

            // 수정 팝업에도 미리 데이터 넣어두기
            $('#editId').val(song.id);
            $('#editWriter').val(song.boardWriter);
            $('#editTitle').val(song.boardTitle);
            $('#editContents').val(song.boardContents);
            $('#editYoutube').val(song.youtubeUrl);
            $('#editPass').val(song.boardPass);

            new bootstrap.Modal(document.getElementById('detailModal')).show();
        },
        error: function() { alert("정보를 가져오는데 실패했습니다."); }
    });
}

// 2. 수정 모드로 전환 (상세 닫고 -> 수정 열기)
function switchToEdit(id) {
    $('#detailModal').modal('hide'); // 상세창 닫기
    setTimeout(() => {
        new bootstrap.Modal(document.getElementById('editModal')).show(); // 수정창 열기
    }, 200);
}

// 3. 수정 완료
function submitEdit() {
    if($('#inputPass').val() != $('#editPass').val()) { alert("비밀번호 불일치!"); return; }
    document.getElementById('editForm').submit();
}

// 4. 글쓰기 팝업 열기
function openWriteModal() {
    $('#writeForm')[0].reset();
    $('#writeSearchResult').hide();
    new bootstrap.Modal(document.getElementById('writeModal')).show();
}

// 5. 노래 검색
function searchMusic() {
    const query = $('#musicSearchInput').val();
    if (!query) return;
    $.ajax({
        type: "get", url: "/board/search", data: { q: query },
        success: function (res) {
            const data = JSON.parse(res);
            let html = "";
            if (!data.results || data.results.length === 0) html = '<li class="p-2 text-center">결과 없음</li>';
            else {
                data.results.forEach(song => {
                    const artist = song.artistName.replace(/'/g, "\\'");
                    const title = song.trackName.replace(/'/g, "\\'");
                    html += `<li class="search-result-item" onclick="selectMusic('${artist}', '${title}', '${song.artworkUrl100}')"><img src="${song.artworkUrl60}"><div><div class="fw-bold">${song.trackName}</div><div class="small text-muted">${song.artistName}</div></div></li>`;
                });
            }
            $('#writeSearchResult').html(html).show();
        }
    });
}

function selectMusic(artist, title, artwork) {
    $('#writeArtist').val(artist);
    $('#writeTitle').val(title);
    $('#writeArtwork').val(artwork);
    $('#writeSearchResult').hide();
}

function submitWrite() {
    if ($('#writeArtist').val() == "" || $('#writePass').val() == "") { alert("정보를 입력하세요!"); return; }
    document.getElementById('writeForm').submit();
}
// ... 기존 코드들 ...

/* =========================================
   3. 메인 검색 기능 (제목 검색)
   ========================================= */
function executeSearch() {
    // 1. 검색어 가져오기 (.search-input 클래스 사용)
    const keyword = document.querySelector('.search-input').value;

    // 2. 검색어가 없으면 경고
    if (!keyword.trim()) {
        alert("검색어를 입력해주세요!");
        return;
    }

    // 3. 페이지 이동 (/board/searchList?q=검색어)
    location.href = '/board/searchList?q=' + encodeURIComponent(keyword);
}

document.addEventListener("DOMContentLoaded", function() {
    const searchInput = document.querySelector('.search-input');
    const searchBtn = document.querySelector('.search-btn');

    if(searchInput) {
        searchInput.addEventListener("keypress", function(e) {
            if (e.key === "Enter") executeSearch();
        });
    }

    if(searchBtn) {
        searchBtn.addEventListener("click", executeSearch);
    }
});
function updateRealTimeData() {
    $.ajax({
        type: "get",
        url: "/board/api/list", // 아까 만든 전체 데이터 API
        success: function(data) {

            // 1. 메인 리스트의 조회수 숫자만 쏙쏙 바꾸기
            data.forEach(song => {
                // id="hits-10" 같은 요소를 찾아서 숫자 변경
                $(`#hits-${song.id}`).text(song.boardHits);
            });

            // 2. 데이터 정렬 (조회수 높은 순) -> 차트용
            data.sort((a, b) => b.boardHits - a.boardHits);
            const top5 = data.slice(0, 5); // 상위 5개만 자르기

            // 3. 실시간 차트 HTML 새로 만들기
            let chartHtml = "";
            top5.forEach((song, index) => {
                chartHtml += `
                    <div class="chart-item" onclick="showDetail(${song.id})" style="cursor: pointer;">
                        <span class="chart-rank" style="color: var(--main-color); font-weight:900; width:30px; text-align:center;">${index + 1}</span>
                        <div class="ms-2 me-auto overflow-hidden" style="min-width: 0;">
                            <div class="fw-bold text-truncate" style="font-size: 13px;">${song.boardTitle}</div>
                            <div class="text-muted text-truncate" style="font-size: 11px;">${song.boardWriter}</div>
                        </div>
                        <div class="ms-2 text-secondary" style="font-size: 11px; white-space: nowrap;">
                            <i class="bi bi-eye-fill"></i> <span>${song.boardHits}</span>
                        </div>
                    </div>
                `;
            });

            // 4. 차트 영역 갈아끼우기
            $('#live-chart-area').html(chartHtml);
        }
    });
}

// 2초(2000ms)마다 실행! (시간 조절 가능)
setInterval(updateRealTimeData, 2000);
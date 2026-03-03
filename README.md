# 🎵 SpringBoot-Music-Archive (오픈형 음원 추천 아카이브)  
> 🌱 **Spring Boot MVC 아키텍처 및 Open API 연동 학습용 토이 프로젝트**  
> 상세 트러블슈팅 및 아키텍처 설계 과정은 [https://www.notion.so/SpringBoot-Music-Archive-31897446a87a800f9553e384eda46096?source=copy_link]에서 확인하실 수 있습니다.  
  
## 1. Project Overview  
  
외부 API(Apple iTunes)를 활용하여 좋아하는 음악을 검색하고, 자신만의 추천 사유와 함께 유튜브 영상을 공유할 수 있는 **오픈형 익명 웹 게시판**입니다. Spring Boot 프레임워크의 정석적인 MVC 설계 패턴과 JPA를 활용한 데이터 영속성 관리를 체득하기 위해 구현했습니다.  

## 2. Tech Stack  
  
* **Backend**: `Java 17`, `Spring Boot`, `Spring Data JPA`  
* **Database**: `MySQL`  
* **Frontend**: `HTML5`, `CSS3`, `JavaScript (Ajax)`, `Thymeleaf`, `Bootstrap 5`  
* **API**: `Apple iTunes Search API`  
  
## 3. Core Features (핵심 기능)  
  
* **Open API 비동기 연동**: `RestTemplate`을 통해 외부 API와 통신하고, Ajax를 활용해 페이지 새로고침 없이 검색 결과(JSON)를 동적으로 렌더링합니다.  
* **안전한 계층 분리 설계**: `Controller - Service - Repository` 계층을 엄격히 분리하고, DB 엔티티 보호를 위해 `DTO`를 통한 데이터 전송 로직을 구현했습니다.  
* **실시간 인기 차트 갱신**: 주기적인 백엔드 API 폴링(Polling)을 통해 전체 게시물의 조회수를 실시간으로 반영하는 동적 차트를 구현했습니다.  
* **영속성 및 권한 관리**: `BaseTimeEntity`를 활용한 생성/수정 시간 자동화 및, 로그인 세션 대신 개별 게시글 비밀번호를 통한 수정/삭제 권한 제어를 구현했습니다.  
  
## 4. Repository Structure  
  
```text  
📦 SpringBoot-Music-Archive  
 ┣ 📂 src/main/java/com/example/demo  
 ┃ ┣ 📂 controller    # API 엔드포인트 및 화면 라우팅 (BoardController 등)  
 ┃ ┣ 📂 dto           # 클라이언트 데이터 전송 객체 (SongDTO)  
 ┃ ┣ 📂 entity        # DB 테이블 매핑 객체 (SongEntity, BaseTimeEntity)  
 ┃ ┣ 📂 repository    # DB 접근 및 쿼리 메소드 계층  
 ┃ ┗ 📂 service       # 핵심 비즈니스 로직 처리 (BoardService)  
 ┣ 📂 src/main/resources  
 ┃ ┣ 📂 static        # CSS, JS 등 정적 리소스 (list.css, list.js)  
 ┃ ┗ 📂 templates     # Thymeleaf 뷰 템플릿 (list, detail, save, update)  
 ┗ 📜 build.gradle    # 프로젝트 의존성 관리  

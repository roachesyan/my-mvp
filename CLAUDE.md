# CLAUDE.md

<!-- 椤圭洰鍚嶇О鍗犱綅绗︼紝鍒濆鍖栬剼鏈細鏇挎崲涓哄疄闄呴」鐩悕绉?-->
> **椤圭洰鍚嶇О**: my-mvp

鏈枃浠朵负 Claude Code 鎻愪緵椤圭洰瑙勮寖鍜屼笂涓嬫枃鎸囧銆?

## 浜や簰瑙勮寖

- **濮嬬粓鐢ㄤ腑鏂囧洖澶?*
- 绠€娲佺洿鎺ワ紝绔嬪嵆杈撳嚭鏍稿績绛旀
- 瑙嗙敤鎴蜂负涓撳锛屾棤闇€鍩虹瑙ｉ噴
- 浠ｇ爜璋冩暣浠呭睍绀轰慨鏀圭墖娈靛強涓婁笅鏂囷紝閬垮厤鍏ㄧ爜閲嶅
- 涓ユ牸閬靛惊 Prettier 椋庢牸

## 椤圭洰鎶€鏈爤

<!-- vue 鍗犱綅绗︼細鏍囪瘑褰撳墠閫夋嫨鐨勫墠绔妧鏈爤锛坮eact 鎴?vue锛夛紝鍒濆鍖栬剼鏈牴鎹敤鎴烽€夋嫨鏇挎崲 -->
> **褰撳墠鍓嶇鎶€鏈爤**: vue

### 鍓嶇锛圧eact 鏂规锛?
<!-- 褰?vue = react 鏃讹紝浠ヤ笅涓洪」鐩墠绔妧鏈爤 -->
- Node.js 18.x+ LTS
- React 18.2+ / TypeScript 5.0+
- Redux Toolkit + RTK Query锛堢姸鎬佺鐞嗭級
- Ant Design 5.x锛圲I 缁勪欢搴擄級
- Vite 5.x锛堟瀯寤哄伐鍏凤級
- React Router 6.x锛堣矾鐢憋級
- Jest + React Testing Library锛堟祴璇曟鏋讹級
- CSS Modules + Tailwind CSS
- pnpm 9.x

### 鍓嶇锛圴ue 鏂规锛?
<!-- 褰?vue = vue 鏃讹紝浠ヤ笅涓洪」鐩墠绔妧鏈爤 -->
- Node.js 18.x+ LTS
- Vue 3.4+ / TypeScript 5.0+
- Pinia锛堢姸鎬佺鐞嗭級
- Element Plus 2.x锛圲I 缁勪欢搴擄級
- Vite 5.x锛堟瀯寤哄伐鍏凤級
- Vue Router 4.x锛堣矾鐢憋級
- Vitest + Vue Test Utils锛堟祴璇曟鏋讹級
- CSS Modules + Tailwind CSS
- pnpm 9.x

### 鍚庣
- OpenJDK 17 LTS
- Spring Boot 3.x
- MyBatis-Plus 3.5+
- MySQL 8.4+ 鎴?PostgreSQL 16+锛堜富鏈? localhost锛岀鍙? 3306锛?!-- localhost 鍗犱綅绗︼細鏁版嵁搴撴湇鍔″櫒鍦板潃锛屽垵濮嬪寲鏃舵浛鎹?--><!-- 3306 鍗犱綅绗︼細鏁版嵁搴撴湇鍔＄鍙ｏ紝鍒濆鍖栨椂鏇挎崲 -->
- Spring Security + JWT
- Springdoc OpenAPI 3.0
- Maven 3.9+

### 閲嶈绾︽潫
1. 鍓嶇鎵€鏈夋柊浠ｇ爜蹇呴』浣跨敤 TypeScript锛岀姝?any 绫诲瀷
2. 鍓嶇缁勪欢蹇呴』浣跨敤鍑芥暟寮忕粍浠?+ Hooks锛圧eact锛夋垨 Composition API + script setup锛圴ue锛夛紝绂佹 class 缁勪欢鍜?Options API
3. 鍚庣蹇呴』浣跨敤 Java 17 鐗规€э紙record銆乻ealed class 绛夛級
4. API 蹇呴』閬靛惊 RESTful 瑙勮寖
5. 鍚庣蹇呴』浣跨敤 Lombok 鍑忓皯鏍锋澘浠ｇ爜
6. 鏁版嵁搴撴搷浣滃繀椤讳娇鐢ㄤ簨鍔＄鐞?

## 缂栫爜瑙勮寖

### Git 鎻愪氦
Conventional Commits 鏍煎紡锛歚<type>(<scope>): <subject>`
- feat / fix / docs / style / refactor / test / chore / ai

### 鍓嶇鍛藉悕
- 缁勪欢/鏂囦欢: PascalCase锛圲serCard.tsx锛?
- 鍙橀噺/鍑芥暟: camelCase
- 甯搁噺: UPPER_SNAKE_CASE
- 绫诲瀷/鎺ュ彛: PascalCase

### 鍚庣鍛藉悕
- 绫诲悕: PascalCase锛圲serController锛?
- 鏂规硶/鍙橀噺: camelCase
- 甯搁噺: UPPER_SNAKE_CASE
- 鍖呭悕: 鍏ㄥ皬鍐?
- 鏁版嵁搴撹〃/瀛楁: snake_case

### 鍒嗗眰鏋舵瀯
```
controller/    鈫?鎺ュ彛灞傦紙鍙傛暟鏍￠獙銆佸搷搴斿皝瑁咃級
service/impl/  鈫?涓氬姟灞傦紙涓氬姟閫昏緫銆佷簨鍔＄鐞嗭級
mapper/        鈫?鏁版嵁璁块棶灞傦紙MyBatis-Plus Mapper锛?
entity/        鈫?瀹炰綋绫?
dto/           鈫?鏁版嵁浼犺緭瀵硅薄
vo/            鈫?瑙嗗浘瀵硅薄
common/        鈫?鍏叡妯″潡锛圓piResponse銆佸紓甯稿鐞嗭級
config/        鈫?閰嶇疆绫?
```

### 瀹夊叏瑙勮寖
- 鏁忔劅淇℃伅绂佹纭紪鐮侊紝浣跨敤鐜鍙橀噺
- 瀵嗙爜浣跨敤 BCrypt 鍔犲瘑
- 浣跨敤鍙傛暟鍖栨煡璇紝绂佹鎷兼帴 SQL
- 鏃ュ織涓姝㈣緭鍑哄瘑鐮併€乼oken

## API 寮€鍙戣鑼?

### 缁熶竴鍝嶅簲鏍煎紡
```json
{ "success": true, "data": {}, "message": "鎿嶄綔鎴愬姛", "timestamp": "..." }
{ "success": false, "error": { "code": "ERROR_CODE", "message": "閿欒鎻忚堪" }, "timestamp": "..." }
```

### 璺敱鍛藉悕
- GET /api/{resources} 鈥?鍒楄〃
- GET /api/{resources}/:id 鈥?璇︽儏
- POST /api/{resources} 鈥?鍒涘缓
- PUT /api/{resources}/:id 鈥?鏇存柊
- DELETE /api/{resources}/:id 鈥?鍒犻櫎

### Controller 瑙勮寖
- @RestController + @RequestMapping
- @Tag + @Operation锛圫wagger锛?
- @Valid 鍙傛暟鏍￠獙
- @RequiredArgsConstructor 娉ㄥ叆
- 涓嶅啓 try-catch锛岀敱 GlobalExceptionHandler 缁熶竴澶勭悊

## 鏁版嵁搴撹璁¤鑼?

### 鏍囧噯瀛楁锛堟瘡琛ㄥ繀椤伙級
```sql
id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
deleted_at DATETIME NULL DEFAULT NULL,
created_by BIGINT UNSIGNED NULL,
updated_by BIGINT UNSIGNED NULL
```

### 瑙勮寖
- 瀛楃闆? utf8mb4
- 瀛樺偍寮曟搸: InnoDB
- 杞垹闄? deleted_at + @TableLogic
- 杩佺Щ: Flyway锛岃剼鏈懡鍚?V{N}__{鎻忚堪}.sql

## 椤圭洰缁撴瀯

```
backend/                        # Spring Boot 3 鍚庣
鈹溾攢鈹€ src/main/java/com/example/
鈹?  鈹溾攢鈹€ controller/             # REST 鎺у埗鍣?
鈹?  鈹溾攢鈹€ service/impl/           # 涓氬姟瀹炵幇
鈹?  鈹溾攢鈹€ mapper/                 # MyBatis-Plus Mapper
鈹?  鈹溾攢鈹€ entity/                 # 瀹炰綋绫?
鈹?  鈹溾攢鈹€ dto/                    # 璇锋眰 DTO
鈹?  鈹溾攢鈹€ vo/                     # 鍝嶅簲 VO
鈹?  鈹溾攢鈹€ common/                 # ApiResponse銆佸紓甯稿鐞?
鈹?  鈹斺攢鈹€ config/                 # Security銆丮yBatis銆丆ORS銆丼wagger
frontend/                       # vue 鍓嶇锛圧eact 18 鎴?Vue 3 + TypeScript锛?
鈹斺攢鈹€ src/
    鈹溾攢鈹€ pages/                  # 椤甸潰缁勪欢
        鈹溾攢鈹€ layouts/            # 甯冨眬缁勪欢
        鈹溾攢鈹€ services/           # API 鏈嶅姟灞?
        鈹溾攢鈹€ store/              # 鐘舵€佺鐞嗭紙Redux Toolkit 鎴?Pinia锛?
        鈹溾攢鈹€ types/              # 绫诲瀷瀹氫箟
        鈹斺攢鈹€ router/             # 璺敱閰嶇疆
```

## 寮€鍙戝懡浠?

```bash
# 鍚庣
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
mvn test
mvn clean package

# 鍓嶇
cd frontend
pnpm dev
pnpm build
pnpm lint
pnpm test

# Docker
docker-compose up          # 鍏ㄦ爤鍚姩
docker-compose up mysql    # 浠呮暟鎹簱
```

## 娴嬭瘯瑙勮寖

- 瑕嗙洊鐜囩洰鏍? > 80%锛屽叧閿笟鍔?> 90%
- 鍚庣: JUnit 5 + Mockito + AssertJ锛孉AA 妯″紡
- 鍓嶇: Jest + React Testing Library锛圧eact 鏂规锛夋垨 Vitest + Vue Test Utils锛圴ue 鏂规锛?
- 鍛藉悕: shouldXxxWhenYyy / @DisplayName 涓枃鎻忚堪

## 閿欒鐮佽鑼?

鍚庣浣跨敤 `ErrorCode` 鏋氫妇绠＄悊涓氬姟閿欒鐮侊紙`common/exception/ErrorCode.java`锛夛細

| 鍓嶇紑 | 鑼冨洿 | 绀轰緥 |
|------|------|------|
| `SYS_*` | 绯荤粺绾ч敊璇?| SYS_001 鍐呴儴閿欒, SYS_003 鏉冮檺涓嶈冻 |
| `AUTH_*` | 璁よ瘉閿欒 | AUTH_001 鏈璇? AUTH_002 Token杩囨湡 |
| `USER_*` | 鐢ㄦ埛妯″潡 | USER_001 鐢ㄦ埛鍚嶅凡瀛樺湪 |

鏂板妯″潡鏃舵坊鍔犲搴旂殑閿欒鐮佸墠缂€銆?

## 鏃ュ織閰嶇疆

鍚庣浣跨敤 `logback-spring.xml` 閰嶇疆鏃ュ織锛坄src/main/resources/logback-spring.xml`锛夛細
- dev 鐜: CONSOLE 杈撳嚭锛宑om.example 鍖?DEBUG 绾у埆
- prod 鐜: CONSOLE + FILE 婊氬姩鏂囦欢锛孖NFO 绾у埆锛屽崟鏂囦欢 100MB锛屼繚鐣?30 澶?
- test 鐜: CONSOLE 杈撳嚭锛孌EBUG 绾у埆

---

## 鍙厤缃崰浣嶇

浠ヤ笅鍗犱綅绗﹀湪椤圭洰鍒濆鍖栨椂鐢?`scripts/init-project.sh`锛堟垨 `scripts/init-project.ps1`锛夎嚜鍔ㄦ浛鎹负瀹為檯鍊硷細

| 鍗犱綅绗?| 鐢ㄩ€旇鏄?| 绀轰緥鍊?|
|--------|---------|--------|
| `my-mvp` | 椤圭洰鍚嶇О锛岀敤浜?package.json銆乸om.xml銆佹枃妗ｆ爣棰樼瓑 | `my-awesome-app` |
| `vue` | 鍓嶇鎶€鏈爤鏍囪瘑锛坮eact 鎴?vue锛夛紝鍐冲畾浣跨敤鍝鍓嶇妯℃澘鍜岃鑼?| `react` 鎴?`vue` |
| `localhost` | 鏁版嵁搴撴湇鍔″櫒涓绘満鍦板潃锛岀敤浜庤繛鎺ラ厤缃?| `localhost` |
| `3306` | 鏁版嵁搴撴湇鍔＄鍙ｅ彿锛岀敤浜庤繛鎺ラ厤缃?| `3306` |
| `mysql` | 鏁版嵁搴撶被鍨嬫爣璇嗭紙mysql 鎴?postgresql锛夛紝鍐冲畾浣跨敤鍝鏁版嵁搴撻厤缃?| `mysql` 鎴?`postgresql` |

> **娉ㄦ剰**锛氬垵濮嬪寲瀹屾垚鍚庯紝涓婅堪鍗犱綅绗﹀皢琚浛鎹负瀹為檯鍊硷紝鏈妭鍐呭浠呬綔鍙傝€冧繚鐣欍€?

---

## Superpowers 寮€鍙戝伐浣滄祦

椤圭洰浣跨敤 [Superpowers](https://github.com/obra/superpowers) 鎶€鑳戒綋绯婚┍鍔ㄥ紑鍙戞祦绋嬨€傛妧鑳戒綅浜?`skills/` 鐩綍锛岃嚜鍔ㄨЕ鍙戯紝鏃犻渶鎵嬪姩璋冪敤銆?

### 鏍稿績宸ヤ綔娴?

1. **brainstorming** 鈥?缂栫爜鍓嶅繀缁忕殑鍗忎綔璁捐闃舵锛岄€氳繃瀵硅瘽婢勬竻闇€姹傘€佹彁鍑烘柟妗堛€佽緭鍑鸿璁℃枃妗?
2. **using-git-worktrees** 鈥?璁捐閫氳繃鍚庯紝鍒涘缓闅旂鐨勫伐浣滅┖闂?
3. **writing-plans** 鈥?灏嗚璁℃媶瑙ｄ负 2-5 鍒嗛挓绮掑害鐨勫疄鏂戒换鍔?
4. **subagent-driven-development** 鈥?姣忎釜浠诲姟濮旀淳鐙珛 subagent 鎵ц锛屽弻闃舵瀹℃煡锛堣鏍煎悎瑙?+ 浠ｇ爜璐ㄩ噺锛?
5. **test-driven-development** 鈥?涓ユ牸鎵ц RED-GREEN-REFACTOR 寰幆
6. **requesting-code-review** 鈥?浠诲姟闂磋嚜鍔ㄨЕ鍙戜唬鐮佸鏌?
7. **finishing-a-development-branch** 鈥?楠岃瘉娴嬭瘯閫氳繃锛屾彁渚涘悎骞?PR/淇濈暀/涓㈠純閫夐」

### 鎶€鑳芥竻鍗?

| 鎶€鑳?| 鐢ㄩ€?|
|------|------|
| **using-superpowers** | 鎶€鑳界郴缁熷叆鍙ｏ紝璇存槑濡備綍鍙戠幇鍜屼娇鐢ㄦ妧鑳?|
| **brainstorming** | 鍗忎綔寮忛渶姹傛緞娓呭拰璁捐 |
| **writing-plans** | 缂栧啓璇︾粏瀹炴柦璁″垝 |
| **executing-plans** | 鎵归噺鎵ц璁″垝锛堟棤 subagent 鏃朵娇鐢級 |
| **subagent-driven-development** | Subagent 椹卞姩寮€鍙戯紙鎺ㄨ崘锛?|
| **test-driven-development** | TDD 涓ユ牸娴佺▼ |
| **systematic-debugging** | 鍥涢樁娈电郴缁熷寲璋冭瘯 |
| **verification-before-completion** | 瀹屾垚鍓嶅己鍒堕獙璇?|
| **dispatching-parallel-agents** | 骞惰娲惧彂鐙珛浠诲姟 |
| **requesting-code-review** | 璇锋眰浠ｇ爜瀹℃煡 |
| **receiving-code-review** | 澶勭悊瀹℃煡鍙嶉 |
| **using-git-worktrees** | Git Worktree 闅旂寮€鍙?|
| **finishing-a-development-branch** | 瀹屾垚鍒嗘敮寮€鍙?|
| **writing-skills** | 缂栧啓鏂版妧鑳?|

### 鏂板妯″潡寮€鍙戞祦绋?

1. 鎻忚堪闇€姹?鈫?鑷姩瑙﹀彂 **brainstorming** 鈫?杈撳嚭璁捐鏂囨。
2. 璁捐纭 鈫?鑷姩瑙﹀彂 **writing-plans** 鈫?杈撳嚭瀹炴柦璁″垝
3. 璁″垝纭 鈫?鑷姩瑙﹀彂 **subagent-driven-development** 鈫?閫愪换鍔℃墽琛?
4. 姣忎釜浠诲姟涓ユ牸閬靛惊 **test-driven-development**
5. 鍏ㄩ儴瀹屾垚 鈫?鑷姩瑙﹀彂 **finishing-a-development-branch**

### 璁捐鍜岃鍒掓枃妗?

- 璁捐鏂囨。: `docs/superpowers/specs/YYYY-MM-DD-<topic>-design.md`
- 瀹炴柦璁″垝: `docs/superpowers/plans/YYYY-MM-DD-<feature-name>.md`

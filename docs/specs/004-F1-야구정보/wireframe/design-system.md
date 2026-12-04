---
name: "야구!게뭔데 — KBO 입문자 안내서 디자인 시스템"
description: "사진·로고·선수 얼굴 없이 글자와 색 띠만으로 야구를 쉽고 명쾌하게 안내하는 모바일 웹앱 와이어프레임 디자인 시스템."
---

> Stitch가 만든 디자인 시스템 (2026-12-04 받음). 원문 그대로 보관한다. 구현할 때는 `frontend/`의 Tailwind 테마로 옮긴다.
> 확인할 것: 구단 색 코드(`team-*`)가 실제 구단 색과 맞는지. 아래 "Components"가 가리키는 `components/*.html`은 받지 않았다.

## Overview

**야구!게뭔데**는 야구를 처음 보는 입문자를 위한 모바일 안내서다. 복잡한 그래픽이나 선수 사진, 구단 로고 없이 **명확한 타이포그래피, 여백, 그리고 구단 고유 색 띠(Color Strip)**만으로 정보를 전달한다.

- **성격:** 친근하지만 어수선하지 않은, 잘 정리된 스포츠 입문 사전
- **시각 원칙:** 밝은 종이 바탕(`#FAF8FF` / `#FFFFFF`) 위에 단 하나의 강조색(`#0037B0`)을 사용해 시선을 집중시키고, 구단 구분과 우승 표시에만 절제된 색 띠를 사용한다.
- **와이어프레임 규격:** 360px 모바일 뷰 기준 단일 컬럼 레이아웃. 상단 앱 바(서비스 이름 + 뒤로 가기)와 하단 4탭(야구 기본 / 리그 운영 / 기록 읽는 법 / 팀·선수)을 일관되게 유지한다.

## Colors

단일 강조색(코발트 블루 `#0037B0` / `#1D4ED8`)과 중립적인 밝은 바탕을 기본으로 한다. 구단 색 띠(`team-*`)와 한국시리즈 우승 표시(`gold-*`)는 얇은 세로 띠, 점, 배지에만 제한적으로 사용한다.

```yaml
colors:
  accent: "#1D4ED8"
  primary-tint: "#EFEFFF"
  on-primary-tint: "#0037B0"
  tier-1: "#0037B0"
  tier-2: "#436CF5"
  tier-3: "#91A7FF"
  tier-4: "#DCE1FF"
  gold-strip: "#D97706"
  gold-tint: "#FEF3C7"
  on-gold-tint: "#92400E"
  team-kia: "#EA0029"
  team-samsung: "#074CA1"
  team-lg: "#C30452"
  team-doosan: "#131230"
  team-kt: "#111111"
  team-ssg: "#CE0E2D"
  team-lotte: "#041E42"
  team-hanwha: "#FC4E00"
  team-nc: "#315288"
  team-kiwoom: "#570514"
  light:
    primary: "#0037B0"
    on-primary: "#FFFFFF"
    primary-container: "#1D4ED8"
    on-primary-container: "#FFFFFF"
    secondary: "#4D5B94"
    on-secondary: "#FFFFFF"
    secondary-container: "#DCE1FF"
    on-secondary-container: "#1D2C63"
    background: "#FAF8FF"
    on-background: "#1A1B23"
    surface: "#FAF8FF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F3F2FE"
    surface-container: "#EDEDF9"
    surface-container-high: "#E8E7F3"
    surface-container-highest: "#E2E1ED"
    on-surface: "#1A1B23"
    on-surface-variant: "#434655"
    outline: "#747686"
    outline-variant: "#C4C5D7"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
  dark:
    primary: "#B7C4FF"
    on-primary: "#002682"
    primary-container: "#1D4ED8"
    on-primary-container: "#CAD3FF"
    secondary: "#B7C4FF"
    on-secondary: "#1D2C63"
    secondary-container: "#35437B"
    on-secondary-container: "#A4B2F1"
    background: "#11131B"
    on-background: "#E2E1ED"
    surface: "#11131B"
    surface-container-lowest: "#0C0E16"
    surface-container-low: "#1A1B23"
    surface-container: "#1E1F27"
    surface-container-high: "#282932"
    surface-container-highest: "#33343D"
    on-surface: "#E2E1ED"
    on-surface-variant: "#C4C5D7"
    outline: "#8E90A0"
    outline-variant: "#434655"
    error: "#FFB4AB"
    on-error: "#690005"
```

## Typography

한글 가독성이 뛰어난 **Noto Sans KR**을 제목과 본문 전체에 사용하고, 순위표·승률·기록 수치에는 고정폭 **Source Code Pro**(`tabular-nums`)를 함께 사용해 숫자가 세로로 깔끔하게 정렬되도록 한다.

```yaml
typography:
  display-sm:
    fontFamily: "Noto Sans KR"
    fontSize: 24px
    fontWeight: 800
    lineHeight: 32px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Noto Sans KR"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Noto Sans KR"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Noto Sans KR"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: -0.1px
  title-md:
    fontFamily: "Noto Sans KR"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 21px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Noto Sans KR"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Noto Sans KR"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Noto Sans KR"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 19px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Noto Sans KR"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Noto Sans KR"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Noto Sans KR"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0px
  mono-md:
    fontFamily: "Source Code Pro"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

모바일 360px 단일 컬럼 유동 그리드를 사용한다. 좌우 여백은 `16px`, 카드 내부 여백은 `14px~16px`, 섹션 간 간격은 `24px`로 유지해 어수선하지 않고 시원한 호흡을 만든다.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 16px
```

## Elevation & Depth

그림자 없이 1px 얇은 테두리(`outline-variant`)와 표면 색 단계(`surface-container-lowest` 카드 vs `surface` 바탕)만으로 위계를 구분하는 플랫 와이어프레임 스타일을 따른다.

## Shapes

친근하면서도 단정한 인상을 주기 위해 카드에는 `12px`, 칩과 배지에는 `9999px` 또는 `6px`의 절제된 둥근 모서리를 사용한다. 구단 색 띠는 폭 `4px~6px`의 세로 막대 또는 둥근 점으로 표현한다.

```yaml
rounded:
  sm: 6px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

탭 전환, 칩 선택, 순위표 "더 보기" 펼침은 `120ms` 내외의 즉각적인 색상·투명도 전환으로 반응한다. 장식용 애니메이션은 사용하지 않는다.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
```

## Voice & Content Strategy

- **말투:** 야구를 처음 보는 친구에게 차분하고 친근하게 설명하는 말투. 전문 용어는 먼저 한 줄로 쉽게 풀고, 필요한 경우에만 링크로 연결한다.
- **외부 링크 표기:** 서비스 밖(KBO 공식 사이트, 구단 홈페이지, 응원가, 지도 등)으로 나가는 모든 링크와 버튼 끝에는 반드시 `↗` 기호를 붙인다.
- **금지 요소:** 사진, 구단 엠블럼/로고, 선수 얼굴 일러스트, 장식용 이모지 아이콘은 절대 사용하지 않는다. 오직 글자, 선, 여백, 색 띠만 사용한다.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`

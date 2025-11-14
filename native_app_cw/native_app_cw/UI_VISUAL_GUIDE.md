# 📸 M-Hike UI - Visual Guide

## 🎨 Màn Hình Chính (Main Screen)

### Design Elements
```
┌─────────────────────────────────────┐
│  🏔️ M-Hike                    ⋮    │ ← Toolbar (Green)
├─────────────────────────────────────┤
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 🔍 Tìm theo tên, vị trí...    │ │ ← Search Card
│  └───────────────────────────────┘ │
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 🏔️  Trip to Mountains         │ │
│  │     ────────────────────────   │ │ ← Hike Card
│  │  📍 Wales      📅 25/10/2025  │ │
│  └───────────────────────────────┘ │
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 🏔️  Snowdon Peak             │ │
│  │     ────────────────────────   │ │
│  │  📍 UK         📅 30/10/2025  │ │
│  └───────────────────────────────┘ │
│                                     │
│                    [➕ Thêm chuyến đi]│ ← Extended FAB
└─────────────────────────────────────┘
```

### Color Scheme
- **Toolbar**: Green (#2E7D32)
- **Search Card**: White with shadow
- **Hike Cards**: White with colored icons
- **FAB**: Green with white icon

---

## 📋 Màn Hình Chi Tiết (Detail Screen)

### Design Elements
```
┌─────────────────────────────────────┐
│  ← Chi tiết chuyến đi         🗑️   │ ← Toolbar
├─────────────────────────────────────┤
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 🏔️ Tên chuyến đi             │ │
│  │ Trip to Mountains             │ │
│  │ ─────────────────────────────  │ │
│  │ 📍 Vị trí: Wales              │ │
│  │ 📅 Ngày: 25/10/2025           │ │ ← Main Info Card
│  └───────────────────────────────┘ │
│                                     │
│  ┌───────────────────────────────┐ │
│  │  🅿️      📏      ⚡            │ │
│  │  Đỗ xe   Độ dài  Độ khó       │ │ ← Stats Card
│  │  Có      10.5km   Khó          │ │   (Light green)
│  └───────────────────────────────┘ │
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 📝 Mô tả                      │ │
│  │ A beautiful mountain trail... │ │ ← Description Card
│  └───────────────────────────────┘ │
│                                     │
│  [✏️ Chỉnh sửa chuyến đi]          │ ← Action Buttons
│  [👁️ Xem quan sát]                 │
│                                     │
└─────────────────────────────────────┘
```

---

## 👁️ Màn Hình Quan Sát (Observations)

### Design Elements
```
┌─────────────────────────────────────┐
│  ← Quan Sát                         │ ← Toolbar
├─────────────────────────────────────┤
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 👁️ 👁️ Quan sát                │ │
│  │ ─────────────────────────────  │ │
│  │ Saw a beautiful waterfall     │ │ ← Observation Card
│  │ 📅 25/10/2025 14:30           │ │   (Light blue)
│  │ ┌──────────────────────────┐  │ │
│  │ │ The water was crystal... │  │ │ ← Comments
│  │ └──────────────────────────┘  │ │
│  └───────────────────────────────┘ │
│                                     │
│                     [➕ Thêm quan sát]│ ← FAB
└─────────────────────────────────────┘
```

---

## 🎨 Color Reference

### Primary Colors
```
Light Theme:
┌──────┐ ┌──────┐ ┌──────┐
│Green │ │Blue  │ │Brown │
│#2E7D32│ │#1976D2│ │#6D4C41│
└──────┘ └──────┘ └──────┘
Primary  Secondary Tertiary

Dark Theme:
┌──────┐ ┌──────┐ ┌──────┐
│L.Green││L.Blue││L.Brown│
│#81C784│ │#64B5F6│ │#A1887F│
└──────┘ └──────┘ └──────┘
```

### Semantic Colors
```
Success   Warning    Error      Info
  ✅        ⚠️         ❌         ℹ️
 Green     Yellow     Red       Blue
```

---

## 📐 Spacing System

```
Tiny    Small   Medium  Large   XLarge  XXLarge
 4dp     8dp     16dp    24dp    32dp    48dp
 •       ••      ••••    •••••   ••••••  ••••••••
```

### Usage Examples
- **Card Padding**: 16dp (medium)
- **Card Margin**: 8dp (small)
- **Button Padding**: 16dp vertical
- **Section Spacing**: 24dp (large)

---

## 🔤 Typography Scale

```
┌─────────────────────────────────────┐
│ Headline Large                      │ 32sp
├─────────────────────────────────────┤
│ Headline Medium                     │ 28sp
├─────────────────────────────────────┤
│ Headline Small                      │ 24sp
├─────────────────────────────────────┤
│ Title Large                         │ 22sp
├─────────────────────────────────────┤
│ Title Medium                        │ 16sp
├─────────────────────────────────────┤
│ Body Large                          │ 16sp
├─────────────────────────────────────┤
│ Body Medium                         │ 14sp
├─────────────────────────────────────┤
│ Label Medium                        │ 12sp
└─────────────────────────────────────┘
```

---

## 🎯 Icon System

### Icon Sizes
```
Small   Medium  Large   XLarge
18dp    24dp    32dp    48dp
 🏔️      🏔️      🏔️      🏔️
```

### Icon Usage
- **List Items**: 24dp (medium)
- **Card Headers**: 32dp (large)
- **Feature Icons**: 48dp (xlarge)
- **Inline Icons**: 18dp (small)

---

## 📱 Component Styles

### Cards
```
┌────────────────────────┐
│                        │ ← Shadow (4dp elevation)
│  Content Here          │
│                        │
└────────────────────────┘
     ╲ ╱
   16dp radius
```

**Specs**:
- Corner Radius: 16dp
- Elevation: 4dp
- Padding: 16dp
- Margin: 8dp

### Buttons
```
┌──────────────────┐
│  ✏️ Button Text │ ← 16dp padding
└──────────────────┘
  ╲           ╱
   12dp radius
```

**Specs**:
- Corner Radius: 12dp
- Padding: 16dp vertical, 24dp horizontal
- No uppercase text
- Icon + Text support

### FAB
```
       ╱─────╲
      │  ➕   │ ← Circle or Extended
       ╲─────╱
      8dp elevation
```

**Specs**:
- Elevation: 8dp
- Margin: 16dp
- Extended variant: Icon + Text

---

## 🌓 Dark Mode Comparison

### Light Mode
```
┌─────────────────────┐
│  🏔️ M-Hike    ⋮    │ ← Dark Green
├─────────────────────┤
│     White BG        │
│  ┌───────────────┐  │
│  │  White Card   │  │ ← Light Gray BG
│  └───────────────┘  │
└─────────────────────┘
```

### Dark Mode
```
┌─────────────────────┐
│  🏔️ M-Hike    ⋮    │ ← Light Green
├─────────────────────┤
│   Dark Gray BG      │
│  ┌───────────────┐  │
│  │  Dark Card    │  │ ← Very Dark BG
│  └───────────────┘  │
└─────────────────────┘
```

---

## ✨ Visual Effects

### Elevation
```
Level 0: No shadow (Flat)
Level 2: Subtle shadow (Buttons)
Level 4: Medium shadow (Cards)
Level 8: High shadow (FAB, Dialogs)
```

### Ripple Effect
```
Touch/Click:
   ●  →  ◉  →  ⦿  →  fade
Initial   Expand   Full   Out
```

---

## 📊 Before vs After

### Main Screen
```
BEFORE:                    AFTER:
┌─────────────┐           ┌─────────────┐
│ Plain List  │           │ Cards with  │
│   Simple    │    →      │  Icons &    │
│   Items     │           │  Elevation  │
└─────────────┘           └─────────────┘
```

### Detail Screen
```
BEFORE:                    AFTER:
┌─────────────┐           ┌─────────────┐
│ Text List   │           │ Themed      │
│ No Icons    │    →      │ Cards with  │
│ Plain BG    │           │ Stats Grid  │
└─────────────┘           └─────────────┘
```

---

## 🎨 Design Principles

### 1. **Hierarchy** 
```
Important
   ↓
 Medium
   ↓
Supporting
```
Size, Weight, Color

### 2. **Consistency**
```
Same spacing everywhere
Same radius everywhere
Same elevation levels
```

### 3. **Clarity**
```
Clear icons
Clear labels
Clear actions
```

### 4. **Beauty**
```
Harmonious colors
Proper spacing
Smooth animations
```

---

## 📱 Responsive Behavior

### Portrait (Phone)
```
┌────────┐
│ Header │
│ Search │
│ List   │
│   ↕    │
│  Scroll│
│   ↕    │
│  FAB   │
└────────┘
```

### Landscape (Phone/Tablet)
```
┌────────────────────────┐
│ Header │ Search │ Menu │
├────────────────────────┤
│  List    │   Detail    │
│  Pane    │   Pane      │
└────────────────────────┘
```

---

## 🎯 Key UI Features

### ✅ Implemented
- Material Design 3
- Dark mode support
- Elevation & shadows
- Ripple effects
- Icon system
- Color theming
- Typography scale
- Spacing system
- Card designs
- Button styles

### 🔜 Future (Optional)
- Animations
- Hero transitions
- Bottom sheets
- Snackbars
- Progress indicators
- Swipe gestures
- Pull to refresh

---

**Last Updated**: November 15, 2025  
**Design System**: Material Design 3  
**Status**: ✅ Production Ready


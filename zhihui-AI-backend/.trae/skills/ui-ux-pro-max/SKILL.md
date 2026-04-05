---
name: "ui-ux-pro-max"
description: "AI-powered design intelligence for professional UI/UX. Invoke when building or improving UI interfaces, selecting colors, typography, or layouts."
---

# UI UX Pro Max - Design Intelligence Skill

An AI skill that provides design intelligence for building professional UI/UX across multiple platforms and frameworks.

## Design System Generation

When building or improving interfaces, follow this reasoning process:

### 1. Product Type Analysis
Match the product type to appropriate design patterns:

| Category | Examples |
|----------|----------|
| Tech & SaaS | SaaS, Micro SaaS, B2B Service, Developer Tool, AI/Chatbot Platform |
| Finance | Fintech/Crypto, Banking, Insurance, Personal Finance Tracker |
| Healthcare | Medical Clinic, Pharmacy, Dental, Veterinary, Mental Health |
| E-commerce | General, Luxury, Marketplace (P2P), Subscription Box, Food Delivery |
| Services | Beauty/Spa, Restaurant, Hotel, Legal, Home Services |
| Creative | Portfolio, Agency, Photography, Gaming, Music Streaming |
| Lifestyle | Habit Tracker, Recipe & Cooking, Meditation, Weather, Diary |

### 2. Style Selection (67 Available Styles)

**Recommended Styles for Different Products:**

| Product Type | Recommended Styles |
|--------------|-------------------|
| Enterprise Apps | Minimalism & Swiss Style, Glassmorphism, Soft UI Evolution |
| Health/Wellness | Neumorphism, Organic Biophilic, Soft UI Evolution |
| Finance/Banking | Minimalism & Swiss Style, Liqui Glass, Dark Mode (OLED) |
| E-commerce | Flat Design, Auror UI, Neobrutalism |
| Creative/Portfolio | Brutalism, Retro-Futurism, Motion-Driven, Vaporwave |
| Gaming | 3D & Hyperrealism, Cyberpunk UI, Pixel Art |

### 3. Color Palette Guidelines

**Industry-Appropriate Colors:**

| Industry | Primary Colors | Avoid |
|----------|---------------|-------|
| Finance/Banking | Blue, Green, Gold | Bright neon, AI purple/pink gradients |
| Healthcare | Blue, Green, White | Dark colors, aggressive reds |
| E-commerce | Brand colors, Orange for CTAs | Too many competing colors |
| Tech/SaaS | Blue, Purple (subtle), Dark | Overly bright combinations |
| Wellness | Soft Pink, Sage Green, Gold | Harsh contrasts |

### 4. Typography Pairings (57 Combinations)

**Recommended Font Pairings:**

| Mood | Fonts | Best For |
|------|-------|----------|
| Professional | Inter / Poppins | SaaS, dashboards, documentation |
| Elegant | Cormorant Garamond / Montserrat | Luxury brands, wellness, beauty |
| Modern | Space Grotesk / DM Sans | Tech products, startups |
| Friendly | Nunito / Open Sans | Education, healthcare, lifestyle |
| Bold | Bebas Neue / Roboto | Gaming, entertainment, portfolios |

**Google Fonts Import:**
```html
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Poppins:wght@400;500;600&display=swap" rel="stylesheet">
```

### 5. Key Effects & Animations

**Recommended Effects:**
- Soft shadows (0 4px 20px rgba(0,0,0,0.08))
- Smooth transitions (200-300ms)
- Gentle hover states with scale/opacity changes
- Border-radius: 8-16px for modern feel

**Anti-Patterns to Avoid:**
- Bright neon colors
- Harsh animations
- AI purple/pink gradients (for banking/finance)
- Emojis as icons (use SVG: Heroicons/Lucide)
- Inconsistent spacing

## Pre-Delivery Checklist

- [ ] No emojis as icons (use SVG: Heroicons/Lucide)
- [ ] cursor-pointer on all clickable elements
- [ ] Hover states with smooth transitions (150-300ms)
- [ ] Light mode: text contrast 4.5:1 minimum
- [ ] Focus states visible for keyboard nav
- [ ] prefers-reduced-motion respected
- [ ] Responsive: 375px, 768px, 1024px, 1440px

## Landing Page Patterns (24 Available)

| Pattern | Best For | Sections |
|---------|----------|----------|
| Hero-Centric | Most products | Hero, Features, CTA |
| Problem-Solution | SaaS, B2B | Problem, Solution, Benefits, CTA |
| Social Proof | E-commerce, Services | Hero, Testimonials, Features, CTA |
| Feature-First | Developer Tools | Features, Demo, Pricing, CTA |
| Story-Driven | Creative, Lifestyle | Story, Journey, Product, CTA |

## Chart Types (25 Available)

| Use Case | Recommended Charts |
|----------|-------------------|
| Comparison | Bar, Column, Grouped Bar |
| Trends | Line, Area, Sparkline |
| Distribution | Pie, Donut, Treemap |
| Relationship | Scatter, Bubble, Heatmap |
| Progress | Gauge, Progress Bar, Radial |

## Tech Stack Guidelines

### Vue 3 + Arco Design (Current Project)

**Component Styling:**
```css
/* Modern card styling */
.card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 24px;
  transition: all 0.3s ease;
}

.card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

/* Button styling */
.btn-primary {
  background: linear-gradient(135deg, #165dff 0%, #0e4fd9 100%);
  border: none;
  border-radius: 8px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(22, 93, 255, 0.3);
}
```

**Typography:**
```css
body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  color: #1d2129;
  line-height: 1.6;
}

h1 { font-size: 2.5rem; font-weight: 700; }
h2 { font-size: 2rem; font-weight: 600; }
h3 { font-size: 1.5rem; font-weight: 600; }
h4 { font-size: 1.25rem; font-weight: 500; }
```

**Color Variables:**
```css
:root {
  --primary: #165dff;
  --primary-hover: #4080ff;
  --success: #00b42a;
  --warning: #ff7d00;
  --danger: #f53f3f;
  --text-primary: #1d2129;
  --text-secondary: #4e5969;
  --text-muted: #86909c;
  --bg-primary: #ffffff;
  --bg-secondary: #f7f8fa;
  --border: #e5e6eb;
}
```

## UX Best Practices

1. **Visual Hierarchy**: Use size, color, and spacing to guide attention
2. **Consistency**: Maintain consistent spacing (8px grid), colors, and typography
3. **Feedback**: Provide immediate visual feedback for user actions
4. **Accessibility**: Ensure WCAG AA compliance with proper contrast ratios
5. **Performance**: Optimize images, lazy load content, minimize layout shifts
6. **Mobile-First**: Design for mobile, then enhance for larger screens

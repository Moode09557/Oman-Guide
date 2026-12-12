-- =========================================================
-- مرشد عُمان (Oman Guide) - Supabase PostgreSQL Schema
-- Run this script in Supabase Dashboard -> SQL Editor
-- =========================================================

-- 1. Tours Table
create table if not exists public.tours (
  id text primary key,
  title_ar text not null,
  title_en text not null,
  subtitle_ar text not null,
  subtitle_en text not null,
  description_ar text not null,
  description_en text not null,
  governorate text not null,
  category text not null,
  price_omr double precision not null,
  duration_hours integer not null,
  rating double precision not null default 4.8,
  reviews_count integer not null default 0,
  guide_id text not null,
  guide_name_ar text not null,
  guide_name_en text not null,
  guide_phone text not null,
  meeting_point_ar text not null,
  meeting_point_en text not null,
  included_services_ar text[] not null default '{}',
  highlights_ar text[] not null default '{}',
  max_group_size integer not null default 8,
  next_available_slot text not null,
  difficulty text not null default 'EASY',
  illustration_type text not null default 'DESERT',
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

-- 2. Tour Guides Table
create table if not exists public.tour_guides (
  id text primary key,
  name_ar text not null,
  name_en text not null,
  title_ar text not null,
  title_en text not null,
  bio_ar text not null,
  bio_en text not null,
  rating double precision not null default 4.9,
  tours_completed integer not null default 0,
  experience_years integer not null default 1,
  phone text not null,
  license_number text not null,
  languages text[] not null default '{}',
  governorate text not null,
  is_available boolean not null default true,
  is_verified boolean not null default true,
  created_at timestamptz not null default now()
);

-- 3. Bookings Table
create table if not exists public.tour_bookings (
  id text primary key,
  tour_id text not null,
  tour_title_ar text not null,
  tour_title_en text not null,
  guide_name_ar text not null,
  date text not null,
  time_slot text not null,
  guests_count integer not null,
  total_amount_omr double precision not null,
  status text not null default 'CONFIRMED',
  payment_method text not null,
  customer_name text not null,
  customer_phone text not null,
  special_notes text not null default '',
  qr_code_seed text not null default '',
  created_at timestamptz not null default now()
);

-- Enable Row Level Security (RLS)
alter table public.tours enable row level security;
alter table public.tour_guides enable row level security;
alter table public.tour_bookings enable row level security;

-- Development policies (public read/write for quick testing; tighten with Supabase Auth before production)
create policy "Allow public access on tours" on public.tours for all using (true) with check (true);
create policy "Allow public access on tour_guides" on public.tour_guides for all using (true) with check (true);
create policy "Allow public access on tour_bookings" on public.tour_bookings for all using (true) with check (true);

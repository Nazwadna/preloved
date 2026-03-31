# Commit Format Guide

Gunakan format commit yang konsisten agar riwayat project mudah dibaca.

## Format utama

```text
<type>(optional-scope): <short summary>
```

Contoh:

- `feat(auth): add owner bootstrap flow`
- `fix(report): handle empty daily transaction list`
- `docs: update setup instructions for db.properties`
- `chore(git): ignore local secret and system files`

## Tipe yang dipakai

- `feat`: fitur baru.
- `fix`: perbaikan bug.
- `docs`: perubahan dokumentasi.
- `refactor`: perubahan struktur kode tanpa ubah perilaku.
- `test`: tambah/perbaikan test.
- `chore`: maintenance (build, tooling, gitignore, dsb).

## Aturan singkat

- Ringkas, maksimal sekitar 50-72 karakter di judul.
- Gunakan kata kerja bentuk dasar: `add`, `update`, `remove`, `refactor`.
- Fokus ke alasan/manfaat perubahan, bukan detail teknis berlebihan.

## Template cepat

```text
<type>(<scope>): <what and why in one line>

- change 1
- change 2
```

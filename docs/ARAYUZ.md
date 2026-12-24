# Web arayüzü tuş kuralları

Yalnızca açık tema vardır; koyu tema eklenmez. Her yeni tuş aşağıdaki tiplerden biridir
(`app.js` içinde `button()` / `keyed()` / `tiled()`, biçimi `style.css` içinde).

| Tip | Sınıf | Ne zaman |
| --- | --- | --- |
| Normal (beyaz) | `btn` | Her sıradan işlem |
| Ana (mavi) | `btn fill` | Ekrandaki asıl işlem; bir ekranda bir tane |
| Tehlikeli (kırmızı yazı) | `btn red` | Silme |
| Yalnız ikon | `btn only` | Yön, +/−; `aria-label` zorunlu |
| Kutu (ikon üstte) | `btn sm tile` | Liste satırındaki işlemler |

- Her tuşta ikon bulunur (`ICONS` listesi, 24x24 çizgi ikon).
- Tuşlar kabartmalıdır ve basılınca çöker; bunu yeni bir sınıfla yeniden tanımlamayın.

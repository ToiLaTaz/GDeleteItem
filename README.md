# GDeleteItem - Plugin Anti Items cho Minecraft


Plugin chặn và tự động xóa item bị cấm trong Minecraft

## 🎯 Tính năng nổi bật

✅ **Tự động xóa item bị cấm** khỏi inventory người chơi  
✅ **Hỗ trợ nhiều action**: pickup, hold, wear, place, craft, interact, inventory click, v.v.  
✅ **Cơ chế bypass linh hoạt**: Cho phép OP hoặc người có quyền bypass  
✅ **Cấu hình qua file YAML** dễ dàng  
✅ **Thông báo + sound effect** khi xóa item  
✅ **Task scheduler** kiểm tra định kỳ  
✅ **Kiểm tra khi player join** server  



## ⚙️ Cấu hình (config.yml)

```yaml
# Danh sách item bị cấm
banned-items:
  - "ELYTRA"
  - "TNT"
  - "SHULKER_SHELL"
  - "SHULKER_BOX"
  - "WHITE_SHULKER_BOX"
  # ... thêm các item khác

# Bypass permissions
bypass:
  op: true              # Cho phép OP bypass
  permission: true      # Cho phép dùng permission bypass
  permission-node: "gdeleteitem.bypass"  # Permission node cho bypass

# Thông báo khi xóa item
messages:
  item-removed: "&c&l[⚠] &fItem &e%item% &fbị cấm đã bị xóa khỏi inventory!"
  reload-success: "&a&l[✓] &fĐã reload config thành công!"
  reload-error: "&c&l[✗] &fCó lỗi khi reload config!"
  admin:
    item-added: "&a&l[✓] &fĐã thêm &e%item% &fvào danh sách cấm!"
    item-removed: "&a&l[✓] &fĐã xóa &e%item% &fkhỏi danh sách cấm!"
    item-exists: "&e&l[!] &fItem &e%item% &fđã có trong danh sách!"
    item-not-found: "&c&l[✗] &fItem &e%item% &fkhông có trong danh sách!"
    invalid-item: "&c&l[✗] &fItem không hợp lệ: &e%item%"
    list-empty: "&e&l[!] &fKhông có item nào bị cấm!"
    list-header: "&6&l=== Danh sách item bị cấm ==="
    list-total: "&7Tổng số: &f%count% &7item"

# Sound effect khi xóa item
sound:
  enabled: true
  sound: "ENTITY_VILLAGER_NO"
  volume: 1.0
  pitch: 1.0

# Task scheduler - kiểm tra inventory định kỳ
scheduler:
  enabled: true
  interval-seconds: 5  # Kiểm tra mỗi 5 giây
  check-on-join: true    # Kiểm tra khi player vào server

# Debug mode (in log khi xóa item)
debug: false
```

## 🎮 Lệnh

| Lệnh | Quyền | Mô tả |
|------|--------|--------|
| `/gdeleteitem add <item>` | `gdeleteitem.admin` | Thêm item vào danh sách cấm |
| `/gdeleteitem remove <item>` | `gdeleteitem.admin` | Xóa item khỏi danh sách cấm |
| `/gdeleteitem list` | `gdeleteitem.admin` | Xem danh sách item bị cấm |
| `/gdeleteitem reload` | `gdeleteitem.admin` | Reload lại config |
| `/gdi reload` | `gdeleteitem.admin` | Alias của lệnh trên |

### 🎯 Tính năng gợi ý (Tab Completion)
Plugin hỗ trợ gợi ý lệnh khi gõ:
- Gõ `/gdeleteitem ` và ấn TAB để xem các lệnh có sẵn
- Gõ `/gdeleteitem add ` và ấn TAB để gợi ý các Material có sẵn
- Gõ `/gdeleteitem remove ` và ấn TAB để gợi ý các item đã bị cấm

Ví dụ:
- `/gdeleteitem add ELY` + TAB → gợi ý `ELYTRA`
- `/gdeleteitem remove SHU` + TAB → gợi ý `SHULKER_BOX`, `SHULKER_SHELL`

## 🛡️ Các action được hỗ trợ

Plugin sẽ chặn item bị cấm trong các tình huống:

- **Pickup**: Khi nhặt item
- **Hold**: Khi cầm item trong tay
- **Wear**: Khi đeo item (armor, elytra)
- **Place**: Khi đặt block
- **Craft**: Khi craft item
- **Interact**: Khi tương tác với item
- **Inventory Click**: Khi click trong inventory
- **Drop**: Khi drop item
- **Swap Hands**: Khi swap item giữa 2 tay
- **Drag**: Khi drag item trong inventory


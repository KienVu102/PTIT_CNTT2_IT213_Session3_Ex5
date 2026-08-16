# Giai thich co che Self-Healing / Error Feedback Loop

## Y tuong

`SelfHealingExtractionService.extractWithRetry(String rawText, int maxRetries)` goi AI de trich xuat thong tin tu van ban dau vao, sau do dung `BeanOutputConverter.convert()` de parse chuoi JSON thanh `ExtractionResult`.

Neu AI tra ve JSON sai dinh dang, thieu ngoac, sai field hoac co them Markdown lam Jackson khong parse duoc, service se bat exception, lay `exception.getMessage()` va dua thong diep loi nay vao prompt moi. Lan goi tiep theo vi vay co them feedback cu the de AI tu sua JSON.

Neu tat ca cac lan retry deu that bai, service tra ve `ExtractionResult.fallback()` thay vi nem loi ra ngoai. Cach nay giup luong ETL khong bi sap va tranh tra loi HTTP 500 cho loi co the khoi phuc.

## Luong xu ly

1. Tao prompt ban dau kem format JSON ma `BeanOutputConverter` yeu cau.
2. Goi AI va nhan chuoi ket qua.
3. Goi `outputConverter.convert(aiResponse)`.
4. Neu parse thanh cong, tra ve record da trich xuat.
5. Neu parse that bai, cong thong diep loi Jackson vao prompt sua loi va goi lai AI.
6. Lap lai toi da `maxRetries` lan.
7. Neu van that bai, tra ve default record/fallback.

## Uu diem

- Tang do ben cua he thong ETL vi loi JSON khong lam dung toan bo pipeline.
- Tan dung thong diep loi chi tiet cua Jackson de AI biet chinh xac loi nam o dau, vi du thieu dau ngoac, sai kieu du lieu hoac field khong hop schema.
- Giam so loi 500 o tang API vi service co ket qua fallback khi khong the sua duoc.
- Phu hop voi cac tac vu structured output, noi loi thuong gap la sai format hon la sai nghiep vu.

## Nhuoc diem va trade-off

### Chi phi token

Moi lan retry la mot lan goi AI moi, nen chi phi token tang theo so lan thu lai. Prompt sua loi con chua them JSON loi, thong diep exception va format schema, vi vay thuong dai hon prompt ban dau.

Neu `maxRetries` qua cao, chi phi co the tang nhanh, dac biet trong ETL batch xu ly nhieu ban ghi. Nen gioi han retry o muc nho, vi du 1 den 3 lan, va log ty le fallback de toi uu prompt goc.

### Latency

Retry lam tang thoi gian phan hoi vi cac lan goi AI dien ra noi tiep. Neu lan goi dau mat 1 giay va retry 2 lan, request co the mat gan 3 giay hoac hon.

Voi API realtime, latency tang co the lam trai nghiem nguoi dung kem di. Voi ETL nen can nhac xu ly bat dong bo, queue, timeout va retry policy rieng cho tung loai job.

### Do tin cay

Co che nay tang do tin cay ve mat van hanh vi loi parse khong con lam sap luong xu ly. Tuy nhien, no khong dam bao du lieu cuoi cung la dung ve nghia. AI co the tao JSON hop le nhung noi dung van sai hoac bi thieu.

Fallback giup he thong on dinh, nhung cung co nguy co che mat loi neu khong log va theo doi. Vi vay nen ket hop voi logging, metric nhu retry count, fallback count, raw response mau loi va canh bao khi ty le fallback cao.

## Ket luan

Self-Healing la giai phap tot de xu ly loi format JSON trong ung dung AI + ETL, nhung phai dung co gioi han. Gia tri lon nhat la tang kha nang chiu loi cua he thong; chi phi phai tra la token cao hon, latency cao hon va can them quan sat he thong de tranh fallback am tham.

# কনটেন্ট ফরম্যাট (assets/content/lessons/lesson_XX.json)

প্রতি লেসনের জন্য একটি ফাইল: `lesson_01.json` … `lesson_50.json`
(লেসন ১–২৫ = N5, ২৬–৫০ = N4)।

- `lesson`: id, level ("N5"/"N4"), titleJa, titleBn, summaryBn
- `vocab[]`: japanese, reading, meaningBn, meaningEn, pos
- `grammar[]`: pattern, explanationBn, examples[] (japanese, reading, translationBn)

## নিয়ম
1. আইডি অটো তৈরি হয় ক্রম থেকে (L01-V001, L01-G01, L01-G01-E1)।
   তাই নতুন আইটেম **সবসময় শেষে** যোগ করুন, ক্রম বদলাবেন না।
2. কনটেন্ট যোগ বা বদলালে `ContentSeeder.CONTENT_VERSION` এক বাড়ান।
3. JSON-এ ডাবল কোটেশন (") ব্যবহার করবেন না; বাংলা লেখায় “ ” ব্যবহার করুন।
4. কনটেন্ট থেকে কোনো আইটেম মুছলে ডেটাবেস থেকে নিজে মুছে যাবে না
   (upsert শুধু যোগ/আপডেট করে); এ জন্য অ্যাপ ডেটা clear করুন বা পরে cleanup যোগ হবে।

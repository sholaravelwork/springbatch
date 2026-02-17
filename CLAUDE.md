# Spring Batch × SVF 帳票システム プロジェクト構成

このドキュメントは、Spring Batchを使用したSVF帳票出力システムの既存プロジェクト構成を説明します。

## 📋 システム概要

Spring Batchを使い、DBからデータを取得→加工→SVF帳票PDF出力を行う帳票バッチシステムです。定時実行（Spring Scheduler / cron）または外部トリガーで各Jobを起動します。

### アーキテクチャフロー

```
外部トリガー / Scheduler
        ↓
Spring Batch JobLauncher
        ↓
Step (Reader → Processor → Writer)
        ↓
SvfPrintService (帳票出力)
        ↓
PDF / 帳票ファイル出力
```

### 登録済みJob一覧

- **invoiceOutputJob** - 請求書出力
- **deliverySlipJob** - 納品書出力
- **salesReportJob** - 売上集計レポート

### 技術スタック

| カテゴリ | 技術 |
|---------|------|
| フレームワーク | Spring Boot 3.2 |
| バッチ | Spring Batch 5.1 |
| 帳票 | SVF for Java |
| ORM | Spring Data JPA |
| DB | Oracle 19c |
| ビルド | Maven 3.9 |
| Java | 21 (LTS) |

### Step処理フロー（共通）

1. **Reader** - DB取得
2. **Processor** - データ加工
3. **Writer** - SVF出力
4. **Listener** - 後処理

chunk-size=100でチャンク処理。エラー時はJobExecutionListenerでログ記録・通知を行います。

## 📁 ディレクトリ構成

```
batch-svf-system/
├── src/main/java/com/example/batch/
│   ├── config/
│   │   ├── BatchConfig.java          ← DataSource / JobRepository 設定
│   │   └── JobConfig.java            ← Job / Step 定義
│   │
│   ├── job/
│   │   ├── invoice/                  ← 請求書出力 Job
│   │   │   ├── InvoiceReader.java
│   │   │   ├── InvoiceProcessor.java
│   │   │   └── InvoiceWriter.java
│   │   ├── delivery/                 ← 納品書出力 Job
│   │   │   ├── DeliveryReader.java
│   │   │   ├── DeliveryProcessor.java
│   │   │   └── DeliveryWriter.java
│   │   └── report/                   ← 売上集計 Job
│   │       ├── SalesReportReader.java
│   │       ├── SalesReportProcessor.java
│   │       └── SalesReportWriter.java
│   │
│   ├── svf/
│   │   ├── SvfPrintService.java      ← SVF API ラッパー
│   │   └── SvfItemWriter.java        ← ItemWriter 基底クラス
│   │
│   ├── entity/
│   │   ├── InvoiceEntity.java
│   │   ├── DeliveryEntity.java
│   │   └── SalesEntity.java
│   │
│   ├── dto/
│   │   ├── InvoiceDto.java
│   │   └── SalesReportDto.java
│   │
│   ├── repository/
│   │   ├── InvoiceRepository.java
│   │   └── SalesRepository.java
│   │
│   └── BatchApplication.java         ← エントリポイント
│
├── src/main/resources/
│   ├── application.yml               ← 環境設定
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── svf/                          ← SVF 帳票フォームファイル
│       ├── invoice.fpt               ← 請求書フォーム
│       ├── delivery.fpt              ← 納品書フォーム
│       └── sales_report.fpt          ← 売上集計フォーム
│
└── pom.xml
```

## ⚙️ 設定ファイル

### BatchConfig.java

JobRepository・TransactionManagerの設定。Spring Batch 5系からは`@EnableBatchProcessing`の挙動が変わっているため注意。

```java
@Configuration
public class BatchConfig {

    /**
     * JobRepository: バッチメタデータ(実行履歴)の永続化設定
     * Spring Batch 5 では DefaultBatchConfiguration を継承する方式が推奨
     */
    @Bean
    public JobRepository jobRepository(DataSource dataSource,
                                        PlatformTransactionManager tx)
            throws Exception {
        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDataSource(dataSource);
        factory.setTransactionManager(tx);
        factory.setDatabaseType("ORACLE");
        factory.setTablePrefix("BATCH_");  // メタテーブルのプレフィクス
        factory.afterPropertiesSet();
        return factory.getObject();
    }

    @Bean
    public JobLauncher jobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        // 非同期実行する場合: launcher.setTaskExecutor(new SimpleAsyncTaskExecutor());
        launcher.afterPropertiesSet();
        return launcher;
    }

    /**
     * バッチ用トランザクションマネージャ
     * 業務DBと Batch メタDBを分ける場合は Qualifier で切り替える
     */
    @Bean
    public PlatformTransactionManager batchTransactionManager(DataSource dataSource) {
        return new JdbcTransactionManager(dataSource);
    }
}
```

### JobConfig.java

全Job / Stepの定義。請求書・納品書・売上集計の3 Jobを登録します。

```java
@Configuration
@RequiredArgsConstructor
public class JobConfig {

    private final JobRepository           jobRepository;
    private final PlatformTransactionManager txManager;

    // ───── 請求書出力 Job ─────
    @Bean
    public Job invoiceOutputJob(
            Step invoiceStep,
            JobExecutionListener invoiceListener) {
        return new JobBuilder("invoiceOutputJob", jobRepository)
                .listener(invoiceListener)
                .start(invoiceStep)
                .build();
    }

    @Bean
    public Step invoiceStep(
            InvoiceReader    reader,
            InvoiceProcessor processor,
            InvoiceWriter    writer) {
        return new StepBuilder("invoiceStep", jobRepository)
                .<InvoiceEntity, InvoiceDto>chunk(100, txManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skipLimit(10)
                .skip(Exception.class)
                .build();
    }

    // ───── 納品書出力 Job ─────
    @Bean
    public Job deliverySlipJob(Step deliveryStep) {
        return new JobBuilder("deliverySlipJob", jobRepository)
                .start(deliveryStep)
                .build();
    }

    // ───── 売上集計レポート Job ─────
    @Bean
    public Job salesReportJob(Step salesReportStep) {
        return new JobBuilder("salesReportJob", jobRepository)
                .start(salesReportStep)
                .build();
    }
}
```

## 📊 Job実装例

### 🧾 請求書出力Job (invoiceOutputJob)

受注テーブルから当月分の請求データを取得し、顧客ごとに集計→SVFで請求書PDFを生成します。

#### InvoiceReader.java

```java
@Component
@StepScope
@RequiredArgsConstructor
public class InvoiceReader implements ItemReader<InvoiceEntity> {

    private final InvoiceRepository repository;

    @Value("#{jobParameters['targetYearMonth']}")
    private String targetYearMonth; // 例: "2024-01"

    private Iterator<InvoiceEntity> iterator;

    @Override
    public InvoiceEntity read() {
        if (iterator == null) {
            YearMonth ym = YearMonth.parse(targetYearMonth);
            List<InvoiceEntity> list =
                repository.findByYearMonth(ym.atDay(1), ym.atEndOfMonth());
            iterator = list.iterator();
        }
        return iterator.hasNext() ? iterator.next() : null;
    }
}
```

#### InvoiceProcessor.java

```java
@Component
public class InvoiceProcessor
        implements ItemProcessor<InvoiceEntity, InvoiceDto> {

    @Override
    public InvoiceDto process(InvoiceEntity entity) {
        // 消費税計算・金額フォーマット・帳票用データ変換
        BigDecimal tax     = entity.getSubtotal().multiply(BigDecimal.valueOf(0.10));
        BigDecimal total   = entity.getSubtotal().add(tax);

        return InvoiceDto.builder()
                .invoiceNo(entity.getInvoiceNo())
                .customerName(entity.getCustomerName())
                .subtotal(entity.getSubtotal())
                .tax(tax)
                .totalAmount(total)
                .issueDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(30))
                .build();
    }
}
```

#### InvoiceWriter.java

```java
@Component
@RequiredArgsConstructor
public class InvoiceWriter extends SvfItemWriter<InvoiceDto> {

    private static final String FORM_PATH = "svf/invoice.fpt";

    public InvoiceWriter(SvfPrintService svfPrintService) {
        super(svfPrintService, FORM_PATH);
    }

    @Override
    protected Map<String, Object> toSvfParams(InvoiceDto dto) {
        // SVF フォームの変数名にマッピング
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("INVOICE_NO",    dto.getInvoiceNo());
        params.put("CUSTOMER_NAME", dto.getCustomerName());
        params.put("SUBTOTAL",      dto.getSubtotal());
        params.put("TAX",           dto.getTax());
        params.put("TOTAL_AMOUNT",  dto.getTotalAmount());
        params.put("ISSUE_DATE",    dto.getIssueDate().toString());
        params.put("DUE_DATE",      dto.getDueDate().toString());
        return params;
    }
}
```

### 📦 納品書出力Job (deliverySlipJob)

出荷テーブルから当日出荷分を取得し、SVFで納品書を出力します。

#### DeliveryReader.java

```java
@Component
@StepScope
public class DeliveryReader implements ItemReader<DeliveryEntity> {

    @Value("#{jobParameters['shipDate'] ?: T(java.time.LocalDate).now().toString()}")
    private String shipDate;

    // ... iterator パターン (InvoiceReader と同様)
}
```

#### DeliveryProcessor.java

```java
@Component
public class DeliveryProcessor
        implements ItemProcessor<DeliveryEntity, DeliveryDto> {

    @Override
    public DeliveryDto process(DeliveryEntity entity) {
        // 住所フォーマット・品番整形など
        return DeliveryDto.builder()
                .slipNo(entity.getSlipNo())
                .deliveryAddress(formatAddress(entity))
                .items(entity.getItems())
                .shipDate(entity.getShipDate())
                .build();
    }

    private String formatAddress(DeliveryEntity e) {
        return e.getPostalCode() + " "
             + e.getPrefecture()
             + e.getCity()
             + e.getStreet();
    }
}
```

### 📈 売上集計レポートJob (salesReportJob)

月次売上をカテゴリ別・担当者別に集計し、SVFレポートフォームに出力します。

#### SalesReportReader.java (JpaPagingItemReader使用)

```java
@Configuration
public class SalesReportReaderConfig {

    @Bean
    @StepScope
    public JpaPagingItemReader<SalesEntity> salesReportReader(
            EntityManagerFactory emf,
            @Value("#{jobParameters['targetMonth']}") String targetMonth) {

        return new JpaPagingItemReaderBuilder<SalesEntity>()
                .name("salesReportReader")
                .entityManagerFactory(emf)
                .queryString("""
                    SELECT s FROM SalesEntity s
                    WHERE FUNCTION('TO_CHAR', s.saleDate, 'YYYY-MM') = :month
                    ORDER BY s.category, s.staffCode
                    """)
                .parameterValues(Map.of("month", targetMonth))
                .pageSize(500)
                .build();
    }
}
```

#### SalesReportProcessor.java

```java
@Component
public class SalesReportProcessor
        implements ItemProcessor<SalesEntity, SalesReportDto> {

    @Override
    public SalesReportDto process(SalesEntity entity) {
        // 前年同月比・達成率の計算などを付加
        return SalesReportDto.builder()
                .category(entity.getCategory())
                .staffName(entity.getStaffName())
                .salesAmount(entity.getAmount())
                .achievementRate(calcAchievementRate(entity))
                .build();
    }
}
```

## 📝 SVF連携

### SvfPrintService.java

SVF for JavaのAPIをラップするサービスクラス。帳票フォーム(.fpt)を指定してデータをバインドし、PDFを生成します。

```java
@Service
@Slf4j
@RequiredArgsConstructor
public class SvfPrintService {

    @Value("${svf.output-dir}")
    private String outputDir;

    @Value("${svf.form-dir}")
    private String formDir;

    /**
     * SVF帳票を PDF として出力する
     *
     * @param formFileName フォームファイル名 (例: "invoice.fpt")
     * @param outputFileName 出力PDFファイル名 (例: "invoice_20240101.pdf")
     * @param params SVFフォームにバインドするパラメータ
     */
    public void printToPdf(
            String formFileName,
            String outputFileName,
            Map<String, Object> params) {

        String formPath   = formDir + "/" + formFileName;
        String outputPath = outputDir + "/" + outputFileName;

        try {
            // ── SVF API 呼び出し ──
            SvfOutput svf = new SvfOutput();
            svf.setFormPath(formPath);
            svf.setOutputType(SvfOutputType.PDF);
            svf.setOutputPath(outputPath);

            // パラメータのバインド
            SvfRecord record = svf.createRecord();
            params.forEach(record::setField);

            svf.output(record);

            log.info("SVF出力完了: {}", outputPath);

        } catch (SvfException e) {
            log.error("SVF出力エラー: form={}, output={}", formPath, outputPath, e);
            throw new SvfPrintException("帳票出力に失敗しました: " + formFileName, e);
        }
    }

    /**
     * 複数ページ (明細行) を持つ帳票の出力
     * チャンク内の全データを1PDF にまとめる場合に使用
     */
    public void printMultiPage(
            String formFileName,
            String outputFileName,
            List<Map<String, Object>> pageParamsList) {

        try {
            SvfOutput svf = new SvfOutput();
            svf.setFormPath(formDir + "/" + formFileName);
            svf.setOutputType(SvfOutputType.PDF);
            svf.setOutputPath(outputDir + "/" + outputFileName);

            for (Map<String, Object> page : pageParamsList) {
                SvfRecord record = svf.createRecord();
                page.forEach(record::setField);
                svf.outputPage(record);
            }
            svf.finish();

        } catch (SvfException e) {
            throw new SvfPrintException("複数ページ帳票出力失敗", e);
        }
    }
}
```

### SvfItemWriter.java

各JobのWriterが継承する抽象基底クラス。SVF出力ロジックを共通化しています。

```java
public abstract class SvfItemWriter<T> implements ItemWriter<T> {

    protected final SvfPrintService svfPrintService;
    protected final String          formFileName;

    protected SvfItemWriter(SvfPrintService svfPrintService, String formFileName) {
        this.svfPrintService = svfPrintService;
        this.formFileName    = formFileName;
    }

    @Override
    public final void write(Chunk<? extends T> chunk) {
        for (T item : chunk.getItems()) {
            Map<String, Object> params = toSvfParams(item);
            String outputFileName = buildOutputFileName(item);
            svfPrintService.printToPdf(formFileName, outputFileName, params);
        }
    }

    /**
     * DTO → SVF パラメータマップに変換 (サブクラスで実装)
     */
    protected abstract Map<String, Object> toSvfParams(T item);

    /**
     * 出力ファイル名の生成 (必要に応じてオーバーライド)
     */
    protected String buildOutputFileName(T item) {
        return formFileName.replace(".fpt", "_")
             + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
             + "_" + System.nanoTime() + ".pdf";
    }
}
```

## 🗄 データ層

### Entity例 (InvoiceEntity.java)

```java
@Entity
@Table(name = "T_INVOICE")
@Data
@NoArgsConstructor
public class InvoiceEntity {

    @Id
    @Column(name = "INVOICE_NO")
    private String invoiceNo;

    @Column(name = "CUSTOMER_CODE")
    private String customerCode;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "SUBTOTAL")
    private BigDecimal subtotal;

    @Column(name = "INVOICE_DATE")
    private LocalDate invoiceDate;

    @Column(name = "STATUS")
    private String status; // "0": 未発行, "1": 発行済
}
```

### DTO例 (InvoiceDto.java)

```java
@Data
@Builder
public class InvoiceDto {
    private String     invoiceNo;
    private String     customerName;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private LocalDate  issueDate;
    private LocalDate  dueDate;
}
```

### Repository例 (InvoiceRepository.java)

```java
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, String> {

    /**
     * 対象月の未発行請求データを取得
     */
    @Query("""
        SELECT i FROM InvoiceEntity i
        WHERE i.invoiceDate BETWEEN :startDate AND :endDate
          AND i.status = '0'
        ORDER BY i.customerCode, i.invoiceNo
        """)
    List<InvoiceEntity> findByYearMonth(
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate
    );
}
```

## ⚙️ 設定ファイル詳細

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/ORCL
    username: batch_user
    password: ${DB_PASSWORD}      # 環境変数から取得
    driver-class-name: oracle.jdbc.OracleDriver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    database-platform: org.hibernate.dialect.OracleDialect

  batch:
    jdbc:
      initialize-schema: never   # 本番: DDLは手動で実行済み
    job:
      enabled: false             # 起動時の自動実行を無効化

# SVF 設定
svf:
  form-dir: /app/forms/svf
  output-dir: /app/output/pdf
  server-host: svf-server.example.com
  server-port: 50080

# ロギング
logging:
  level:
    com.example.batch: INFO
    org.springframework.batch: INFO
```

### pom.xml (主要依存のみ抜粋)

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.3</version>
</parent>

<dependencies>

    <!-- Spring Batch -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-batch</artifactId>
    </dependency>

    <!-- JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- Oracle JDBC -->
    <dependency>
        <groupId>com.oracle.database.jdbc</groupId>
        <artifactId>ojdbc11</artifactId>
        <version>23.3.0.23.09</version>
    </dependency>

    <!-- SVF for Java (社内Mavenリポジトリ or ローカルinstall) -->
    <dependency>
        <groupId>com.svf</groupId>
        <artifactId>svf-for-java</artifactId>
        <version>11.0</version>
        <scope>system</scope>
        <systemPath>${project.basedir}/lib/svf-for-java.jar</systemPath>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>

    <!-- テスト -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.batch</groupId>
        <artifactId>spring-batch-test</artifactId>
        <scope>test</scope>
    </dependency>

</dependencies>
```

## 📌 重要な注意事項

### Spring Batch 5系の変更点

- `@EnableBatchProcessing`の挙動が変更されています
- `DefaultBatchConfiguration`を継承する方式が推奨されています
- JobRepositoryの設定方法が変わっています

### SVF連携のポイント

1. **変数名の一致**: フォームファイルの変数名と`toSvfParams()`のキー名を完全一致させる
2. **計算ロジックの配置**: Processorでデータ加工、Writerは値を渡すだけ
3. **@StepScope**: JobParametersを使うBeanには必ず`@StepScope`を付与

### トラブルシューティング

- 帳票に値が出力されない → 変数名の大文字小文字を確認
- JobParameterが取得できない → `@StepScope`の付け忘れを確認
- 同じパラメータで再実行できない → JobParametersにタイムスタンプを付与

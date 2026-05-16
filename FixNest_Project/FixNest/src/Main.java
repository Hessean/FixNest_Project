import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import behavioral.*;
import creational.*;
import structural.*;
import model.ServiceRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Main extends Application {

    private ServiceFacade facade = new ServiceFacade();
    private CommandManager commandManager = new CommandManager();
    private NotificationService notificationService = new NotificationService();
    private ServiceDatabase db = ServiceDatabase.getInstance();
    private Stage primaryStage;

    private ObservableList<ServiceRequest> tableData = FXCollections.observableArrayList();
    private ObservableList<String> historyData = FXCollections.observableArrayList();

    private Label totalLbl, assignedLbl, completedLbl, cancelledLbl;
    private StackPane contentArea = new StackPane();
    private String currentPage = "dashboard";
    private Button navDash, navReq, navWork, navHist;

    // Extended worker pool - multiple workers per specialty
    private static final String[][] WORKER_POOL = {
        {"Ahmed Hassan",   "Plumbing",         "$50/hr", "#4facfe", "🔧", "32 jobs", "⭐⭐⭐⭐⭐"},
        {"Omar Saeed",     "Plumbing",         "$45/hr", "#4facfe", "🔧", "18 jobs", "⭐⭐⭐⭐"},
        {"Youssef Nour",   "Plumbing",         "$55/hr", "#4facfe", "🔧", "41 jobs", "⭐⭐⭐⭐⭐"},
        {"Mohamed Ali",    "Electrical",       "$60/hr", "#f7971e", "⚡", "27 jobs", "⭐⭐⭐⭐⭐"},
        {"Tarek Ibrahim",  "Electrical",       "$55/hr", "#f7971e", "⚡", "15 jobs", "⭐⭐⭐⭐"},
        {"Hassan Mahmoud", "Electrical",       "$65/hr", "#f7971e", "⚡", "50 jobs", "⭐⭐⭐⭐⭐"},
        {"Khaled Omar",    "Carpentry",        "$45/hr", "#43e97b", "🪚", "22 jobs", "⭐⭐⭐⭐"},
        {"Amr Gamal",      "Carpentry",        "$50/hr", "#43e97b", "🪚", "11 jobs", "⭐⭐⭐"},
        {"Samir Farouk",   "Appliance Repair", "$55/hr", "#667eea", "🔌", "38 jobs", "⭐⭐⭐⭐⭐"},
        {"Walid Mostafa",  "Appliance Repair", "$50/hr", "#667eea", "🔌", "20 jobs", "⭐⭐⭐⭐"},
        {"Tarek Nabil",    "Painting",         "$40/hr", "#f093fb", "🎨", "14 jobs", "⭐⭐⭐⭐"},
        {"Adel Karim",     "Painting",         "$38/hr", "#f093fb", "🎨", "9 jobs",  "⭐⭐⭐"},
        {"Hossam Adel",    "Cleaning",         "$35/hr", "#38f9d7", "🧹", "29 jobs", "⭐⭐⭐⭐⭐"},
        {"Mahmoud Fathy",  "Cleaning",         "$32/hr", "#38f9d7", "🧹", "17 jobs", "⭐⭐⭐⭐"},
        {"Sherif Lotfy",   "Cleaning",         "$38/hr", "#38f9d7", "🧹", "25 jobs", "⭐⭐⭐⭐⭐"},
    };

    // Assign worker randomly from specialty pool
    private String getWorkerForService(String serviceType) {
        List<String[]> matching = Arrays.stream(WORKER_POOL)
            .filter(w -> w[1].equals(serviceType))
            .collect(java.util.stream.Collectors.toList());
        if (matching.isEmpty()) return "Available Worker";
        return matching.get(new Random().nextInt(matching.size()))[0];
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("FixNest - Home Maintenance & Repair Services");
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d0d1a;");
        root.setLeft(buildSidebar());
        contentArea.setStyle("-fx-background-color: #0d0d1a;");
        root.setCenter(contentArea);
        showPage("dashboard");
        stage.setScene(new Scene(root, 1280, 800));
        stage.show();
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(240);
        sidebar.setMinWidth(240);
        sidebar.setStyle("-fx-background-color: #11112a;");

        // Logo
        HBox logoBox = new HBox(14);
        logoBox.setPadding(new Insets(30, 20, 26, 20));
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setStyle("-fx-background-color: #18183a;");
        StackPane lc = new StackPane();
        Circle circle = new Circle(26);
        circle.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web("#667eea")), new Stop(1,Color.web("#764ba2"))));
        Label li = new Label("🏠"); li.setFont(Font.font(20));
        lc.getChildren().addAll(circle, li);
        VBox ltb = new VBox(3);
        Label an = new Label("FixNest"); an.setFont(Font.font("Arial",FontWeight.BOLD,22)); an.setTextFill(Color.WHITE);
        Label tg = new Label("Repair Services"); tg.setFont(Font.font("Arial",12)); tg.setTextFill(Color.web("#9999cc"));
        ltb.getChildren().addAll(an, tg);
        logoBox.getChildren().addAll(lc, ltb);

        // Nav
        VBox navBox = new VBox(4);
        navBox.setPadding(new Insets(24, 14, 14, 14));
        navDash = navBtn("🏠", "Dashboard",  "dashboard");
        navReq  = navBtn("📋", "Requests",   "requests");
        navWork = navBtn("👷", "Workers",    "workers");
        navHist = navBtn("📜", "History",    "history");
        navBox.getChildren().addAll(
            sectionLbl("OVERVIEW"), navDash,
            sectionLbl("MANAGE"),   navReq, navWork, navHist
        );

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        // Patterns list at bottom
        VBox pBox = new VBox(6);
        pBox.setPadding(new Insets(18));
        pBox.setStyle("-fx-background-color: #18183a; -fx-background-radius: 12;");
        Label pt = new Label("DESIGN PATTERNS");
        pt.setFont(Font.font("Arial",FontWeight.BOLD,10)); pt.setTextFill(Color.web("#555588"));
        pBox.getChildren().add(pt);
        String[][] pats = {{"🔵","Singleton"},{"🟣","Factory Method"},{"🟤","Facade"},
                           {"🟠","Decorator"},{"🟡","Command"},{"🟢","Observer"},{"🔴","State"}};
        for (String[] p : pats) {
            Label pl = new Label(p[0]+" "+p[1]); pl.setFont(Font.font("Arial",11));
            pl.setTextFill(Color.web("#8888bb")); pBox.getChildren().add(pl);
        }
        VBox pWrap = new VBox(pBox); pWrap.setPadding(new Insets(0,14,18,14));

        sidebar.getChildren().addAll(logoBox, navBox, spacer, pWrap);
        return sidebar;
    }

    private Button navBtn(String icon, String label, String page) {
        Button btn = new Button(icon + "   " + label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(14, 18, 14, 18));
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btn.setStyle(navStyle(false));
        btn.setOnAction(e -> showPage(page));
        btn.setOnMouseEntered(e -> { if(!currentPage.equals(page)) btn.setStyle(navHover()); });
        btn.setOnMouseExited(e  -> { btn.setStyle(navStyle(currentPage.equals(page))); });
        return btn;
    }

    private Label sectionLbl(String t) {
        Label l = new Label(t); l.setFont(Font.font("Arial",FontWeight.BOLD,10));
        l.setTextFill(Color.web("#444477")); l.setPadding(new Insets(14,8,4,8)); return l;
    }

    private String navStyle(boolean active) {
        return active
            ? "-fx-background-color:linear-gradient(to right,#667eea,#764ba2);-fx-text-fill:white;-fx-background-radius:12;-fx-cursor:hand;"
            : "-fx-background-color:transparent;-fx-text-fill:#8888bb;-fx-background-radius:12;-fx-cursor:hand;";
    }
    private String navHover() {
        return "-fx-background-color:#1e1e40;-fx-text-fill:white;-fx-background-radius:12;-fx-cursor:hand;";
    }

    private void showPage(String page) {
        currentPage = page;
        for (Button[] pair : new Button[][]{{navDash},{navReq},{navWork},{navHist}}) pair[0].setStyle(navStyle(false));
        navDash.setStyle(navStyle(page.equals("dashboard")));
        navReq.setStyle(navStyle(page.equals("requests")));
        navWork.setStyle(navStyle(page.equals("workers")));
        navHist.setStyle(navStyle(page.equals("history")));
        Node np;
        switch(page) {
            case "dashboard": np = buildDashboard(); break;
            case "requests":  np = buildRequests();  break;
            case "workers":   np = buildWorkers();   break;
            case "history":   np = buildHistory();   break;
            default:          np = buildDashboard();
        }
        FadeTransition ft = new FadeTransition(javafx.util.Duration.millis(200), np);
        ft.setFromValue(0); ft.setToValue(1);
        contentArea.getChildren().setAll(np);
        ft.play();
    }

    // ── DASHBOARD ────────────────────────────────────────────────────────────
    private ScrollPane buildDashboard() {
        VBox page = page();

        // Header
        page.getChildren().add(pageHeader("🏠", "Dashboard", "Welcome back! Here's your service overview."));

        // Stats
        totalLbl=lbl0(); assignedLbl=lbl0(); completedLbl=lbl0(); cancelledLbl=lbl0();
        HBox stats = new HBox(16,
            stat("📋","Total Requests",  totalLbl,    "#667eea","#764ba2"),
            stat("⚡","In Progress",     assignedLbl, "#f7971e","#ffd200"),
            stat("✅","Completed",       completedLbl,"#43e97b","#00c9a7"),
            stat("❌","Cancelled",       cancelledLbl,"#f093fb","#f5576c")
        );
        updateStats();

        // Middle row: chart + recent + quick actions
        HBox middle = new HBox(16);
        middle.setPrefHeight(280);

        // Chart
        VBox chartCard = card(); chartCard.setPrefWidth(360); chartCard.setMinWidth(360);
        Label chartT = cardTitle("📊  Services Chart");
        Canvas cv = new Canvas(320, 210);
        drawChart(cv.getGraphicsContext2D());
        chartCard.getChildren().addAll(chartT, cv);

        // Recent requests
        VBox recentCard = card(); HBox.setHgrow(recentCard, Priority.ALWAYS);
        Label recentT = cardTitle("🕐  Recent Activity");
        recentCard.getChildren().add(recentT);
        List<ServiceRequest> all = db.getAllRequests();
        if (all.isEmpty()) {
            Label e = new Label("No requests yet — go book a service!"); e.setTextFill(Color.web("#555588")); e.setFont(Font.font("Arial",14));
            recentCard.getChildren().add(e);
        } else {
            List<ServiceRequest> recent = all.subList(Math.max(0,all.size()-6), all.size());
            for (ServiceRequest r : recent) recentCard.getChildren().add(recentRow(r));
        }

        // Quick actions
        VBox qaCard = card(); qaCard.setPrefWidth(220); qaCard.setMinWidth(220);
        qaCard.getChildren().add(cardTitle("⚡  Quick Stats"));
        long total = db.getAllRequests().size();
        qaCard.getChildren().addAll(
            quickStat("Total Workers", String.valueOf(WORKER_POOL.length), "#667eea"),
            quickStat("Service Types", "6", "#f7971e"),
            quickStat("Total Bookings", String.valueOf(total), "#43e97b"),
            quickStat("Add-on Options", "3", "#f093fb"),
            quickStat("Patterns Used", "7", "#764ba2")
        );

        middle.getChildren().addAll(chartCard, recentCard, qaCard);
        page.getChildren().addAll(stats, middle);

        return wrap(page);
    }

    private VBox quickStat(String label, String value, String color) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12,14,12,14));
        row.setStyle("-fx-background-color:#16163a;-fx-background-radius:10;");
        Rectangle bar = new Rectangle(4,36); bar.setFill(Color.web(color)); bar.setArcWidth(4); bar.setArcHeight(4);
        VBox info = new VBox(2);
        Label v = new Label(value); v.setFont(Font.font("Arial",FontWeight.BOLD,20)); v.setTextFill(Color.web(color));
        Label l = new Label(label); l.setFont(Font.font("Arial",12)); l.setTextFill(Color.web("#8888bb"));
        info.getChildren().addAll(v,l);
        row.getChildren().addAll(bar, info);
        return new VBox(row);
    }

    private void drawChart(GraphicsContext gc) {
        String[] svcs = {"Plumb","Elec","Carp","Appl","Paint","Clean"};
        String[] cols  = {"#4facfe","#f7971e","#43e97b","#667eea","#f093fb","#38f9d7"};
        int[] counts = new int[6];
        for (ServiceRequest r : db.getAllRequests()) {
            switch(r.getServiceType()) {
                case "Plumbing":         counts[0]++; break;
                case "Electrical":       counts[1]++; break;
                case "Carpentry":        counts[2]++; break;
                case "Appliance Repair": counts[3]++; break;
                case "Painting":         counts[4]++; break;
                case "Cleaning":         counts[5]++; break;
            }
        }
        int max=1; for(int c:counts) if(c>max) max=c;
        double barW=36, gap=16, startX=28, chartH=150, baseY=175;
        gc.setFill(Color.web("#16163a")); gc.fillRoundRect(0,0,320,210,12,12);
        gc.setStroke(Color.web("#2a2a50")); gc.setLineWidth(1);
        for(int i=0;i<=4;i++) {
            double y=baseY-(chartH*i/4.0);
            gc.strokeLine(startX-4,y,312,y);
            gc.setFill(Color.web("#444477")); gc.setFont(javafx.scene.text.Font.font(9));
            gc.fillText(String.valueOf(max*i/4),2,y+3);
        }
        for(int i=0;i<svcs.length;i++) {
            double x=startX+i*(barW+gap);
            double bh=counts[i]==0?3:(chartH*counts[i]/(double)max);
            gc.setFill(Color.web(cols[i]+"55")); gc.fillRoundRect(x,baseY-bh,barW,bh,6,6);
            gc.setFill(Color.web(cols[i]));      gc.fillRoundRect(x,baseY-bh,barW,10,6,6);
            gc.setFill(Color.WHITE); gc.setFont(javafx.scene.text.Font.font("Arial",javafx.scene.text.FontWeight.BOLD,11));
            gc.fillText(String.valueOf(counts[i]),x+barW/2-4,baseY-bh-6);
            gc.setFill(Color.web("#8888bb")); gc.setFont(javafx.scene.text.Font.font(9));
            gc.fillText(svcs[i],x+2,baseY+13);
        }
    }

    private HBox recentRow(ServiceRequest r) {
        HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10,14,10,14));
        row.setStyle("-fx-background-color:#16163a;-fx-background-radius:8;");
        Label id = new Label(r.getId()); id.setFont(Font.font("Arial",FontWeight.BOLD,12));
        id.setTextFill(Color.web("#667eea")); id.setMinWidth(75);
        Label svc = new Label(r.getServiceType()); svc.setTextFill(Color.web("#ccccee")); svc.setFont(Font.font("Arial",13));
        Region sp = new Region(); HBox.setHgrow(sp,Priority.ALWAYS);
        HBox pill = statusPill(r.getStatus());
        row.getChildren().addAll(id,svc,sp,pill);
        return row;
    }

    // ── REQUESTS ─────────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private ScrollPane buildRequests() {
        VBox page = page();
        page.getChildren().add(pageHeader("📋","Requests","Book and manage all home service requests"));

        // Form card
        VBox formCard = card();
        formCard.getChildren().add(cardTitle("➕  New Service Booking"));

        HBox row1 = new HBox(14); row1.setAlignment(Pos.CENTER_LEFT);
        TextField clientF = field("👤  Client Name", 220);
        ComboBox<String> svcBox = combo(WorkerFactory.getServiceTypes(), "🔧  Service Type", 200);
        row1.getChildren().addAll(clientF, svcBox);

        HBox row2 = new HBox(20); row2.setAlignment(Pos.CENTER_LEFT);
        CheckBox wChk = chk("🛡   3-Month Warranty  (+$20)");
        CheckBox pChk = chk("⚡   Priority Service  (+$30)");
        CheckBox tChk = chk("🧰   Tools Included    (+$10)");
        Button bookBtn = bigBtn("✅   Book Service", "#667eea","#764ba2");
        Region sp0 = new Region(); HBox.setHgrow(sp0,Priority.ALWAYS);
        row2.getChildren().addAll(wChk, pChk, tChk, sp0, bookBtn);

        bookBtn.setOnAction(e -> {
            String client = clientF.getText().trim();
            String svc = svcBox.getValue();
            if(client.isEmpty()||svc==null){showToast("⚠️  Please fill all fields!","#f5576c");return;}
            BookServiceCommand cmd = new BookServiceCommand(facade,client,svc,notificationService);
            commandManager.executeCommand(cmd);
            ServiceRequest req = cmd.getBookedRequest();
            if(wChk.isSelected()) new WarrantyDecorator(req).applyFeature();
            if(pChk.isSelected()) new PriorityDecorator(req).applyFeature();
            if(tChk.isSelected()) new ToolsIncludedDecorator(req).applyFeature();
            historyData.add("✅  Booked "+req.getId()+" — "+svc+" for "+client);
            clientF.clear(); svcBox.setValue(null);
            wChk.setSelected(false); pChk.setSelected(false); tChk.setSelected(false);
            refreshAll(); showToast("✅  Booked!\nWorker: "+req.getWorkerName(),"#43e97b");
        });

        formCard.getChildren().addAll(row1, row2);

        // Table card
        VBox tableCard = card(); VBox.setVgrow(tableCard,Priority.ALWAYS);
        tableCard.getChildren().add(cardTitle("📋  All Service Requests"));

        // Search + filter + actions row
        HBox actRow = new HBox(12); actRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchF = field("🔍  Search client or service...", 280);
        ComboBox<String> filterBox = combo(
            new String[]{"All Status","PENDING","ASSIGNED","IN_PROGRESS","COMPLETED","CANCELLED"},
            "Filter by status", 180);
        filterBox.setValue("All Status");
        Region sp1 = new Region(); HBox.setHgrow(sp1,Priority.ALWAYS);
        Button undoBtn     = midBtn("↩  Undo",     "#f7971e","#ffd200");
        Button completeBtn = midBtn("✔  Complete",  "#43e97b","#00c9a7");
        Button cancelBtn   = midBtn("❌  Cancel",   "#f093fb","#f5576c");
        actRow.getChildren().addAll(searchF, filterBox, sp1, undoBtn, completeBtn, cancelBtn);

        TableView<ServiceRequest> tbl = buildTable();
        VBox.setVgrow(tbl,Priority.ALWAYS);

        FilteredList<ServiceRequest> filtered = new FilteredList<>(tableData,p->true);
        tbl.setItems(filtered);
        searchF.textProperty().addListener((o,ov,nv)->applyFilter(filtered,nv,filterBox.getValue()));
        filterBox.valueProperty().addListener((o,ov,nv)->applyFilter(filtered,searchF.getText(),nv));

        completeBtn.setOnAction(e->{
            ServiceRequest sel=tbl.getSelectionModel().getSelectedItem();
            if(sel==null){showToast("⚠️  Select a request first!","#f5576c");return;}
            facade.completeService(sel.getId());
            notificationService.notifyAll(sel.getId(),"COMPLETED","Completed!");
            historyData.add("✔  Completed "+sel.getId()+" — "+sel.getServiceType());
            refreshAll(); showToast("🎉  Service Completed!","#43e97b");
        });
        cancelBtn.setOnAction(e->{
            ServiceRequest sel=tbl.getSelectionModel().getSelectedItem();
            if(sel==null){showToast("⚠️  Select a request first!","#f5576c");return;}
            CancelServiceCommand cmd=new CancelServiceCommand(facade,sel.getId(),sel.getStatus(),notificationService);
            commandManager.executeCommand(cmd);
            historyData.add("❌  Cancelled "+sel.getId()+" — "+sel.getServiceType());
            refreshAll(); showToast("❌  Request Cancelled","#f5576c");
        });
        undoBtn.setOnAction(e->{
            if(!commandManager.canUndo()){showToast("⚠️  Nothing to undo!","#f5576c");return;}
            commandManager.undoLast();
            historyData.add("↩  Undo performed");
            refreshAll(); showToast("↩  Undo Successful!","#f7971e");
        });

        tableCard.getChildren().addAll(actRow, tbl);
        page.getChildren().addAll(formCard, tableCard);
        return wrap(page);
    }

    @SuppressWarnings("unchecked")
    private TableView<ServiceRequest> buildTable() {
        TableView<ServiceRequest> tbl = new TableView<>(tableData);
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tbl.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tbl.setPrefHeight(400);
        tbl.setStyle("-fx-background-color:#16163a;-fx-table-cell-border-color:#1e1e40;");
        tbl.setRowFactory(tv->{
            TableRow<ServiceRequest> row=new TableRow<>();
            row.setStyle("-fx-background-color:#16163a;");
            row.selectedProperty().addListener((o,w,is)->
                row.setStyle(is?"-fx-background-color:#28285a;":"-fx-background-color:#16163a;"));
            return row;
        });

        TableColumn<ServiceRequest,String> statusCol=new TableColumn<>("📍 Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(c->new TableCell<>(){
            protected void updateItem(String s,boolean empty){
                super.updateItem(s,empty);
                if(empty||s==null){setGraphic(null);setStyle("-fx-background-color:#16163a;");return;}
                setGraphic(statusPill(s)); setText(null); setStyle("-fx-background-color:#16163a;");
            }
        });

        tbl.getColumns().addAll(
            tc("🔖 ID","id",90), tc("👤 Client","clientName",120),
            tc("🔧 Service","serviceType",140), tc("👷 Worker","workerName",150),
            statusCol, tc("✨ Add-ons","extraFeatures",200)
        );
        return tbl;
    }

    private void applyFilter(FilteredList<ServiceRequest> fl, String text, String status) {
        fl.setPredicate(r -> {
            boolean sm = status==null||status.equals("All Status")||r.getStatus().equals(status);
            boolean tm = text==null||text.isEmpty()||
                r.getClientName().toLowerCase().contains(text.toLowerCase())||
                r.getServiceType().toLowerCase().contains(text.toLowerCase());
            return sm&&tm;
        });
    }

    // ── WORKERS ──────────────────────────────────────────────────────────────
    private ScrollPane buildWorkers() {
        VBox page = page();
        page.getChildren().add(pageHeader("👷","Workers","All available workers and their specialties"));

        // Summary bar
        HBox summaryBar = new HBox(16);
        String[] specs = {"Plumbing","Electrical","Carpentry","Appliance Repair","Painting","Cleaning"};
        String[] sColors = {"#4facfe","#f7971e","#43e97b","#667eea","#f093fb","#38f9d7"};
        for(int i=0;i<specs.length;i++) {
            final String specName = specs[i]; final String specColor2 = sColors[i]; long count = Arrays.stream(WORKER_POOL).filter(w->w[1].equals(specName)).count();
            HBox pill = new HBox(8); pill.setAlignment(Pos.CENTER);
            pill.setPadding(new Insets(10,16,10,16));
            pill.setStyle("-fx-background-color:"+sColors[i]+"22;-fx-background-radius:30;-fx-border-color:"+sColors[i]+"55;-fx-border-radius:30;");
            HBox.setHgrow(pill,Priority.ALWAYS);
            Label cnt = new Label(String.valueOf(count)+" workers"); cnt.setFont(Font.font("Arial",FontWeight.BOLD,13)); cnt.setTextFill(Color.web(specColor2));
            Label spc = new Label(specs[i]); spc.setFont(Font.font("Arial",11)); spc.setTextFill(Color.web(specColor2+"cc"));
            pill.getChildren().addAll(new VBox(2,cnt,spc));
            summaryBar.getChildren().add(pill);
        }
        page.getChildren().add(summaryBar);

        // Worker cards grid - 3 per row
        for(int row=0; row<(WORKER_POOL.length+2)/3; row++) {
            HBox rowBox = new HBox(16);
            for(int col=0; col<3; col++) {
                int idx = row*3+col;
                if(idx>=WORKER_POOL.length) {
                    Region filler = new Region(); HBox.setHgrow(filler,Priority.ALWAYS); rowBox.getChildren().add(filler);
                } else {
                    rowBox.getChildren().add(workerCard(WORKER_POOL[idx]));
                }
            }
            page.getChildren().add(rowBox);
        }
        return wrap(page);
    }

    private VBox workerCard(String[] w) {
        VBox card = new VBox(12); card.setPadding(new Insets(24));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color:#16163a;-fx-background-radius:16;");
        HBox.setHgrow(card,Priority.ALWAYS);
        DropShadow sh=new DropShadow(); sh.setColor(Color.web(w[3]+"44")); sh.setRadius(18); sh.setOffsetY(6); card.setEffect(sh);

        // Avatar
        StackPane av=new StackPane();
        Circle ci=new Circle(40);
        ci.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web(w[3])),new Stop(1,Color.web(w[3]+"88"))));
        Label ic=new Label(w[4]); ic.setFont(Font.font(26));
        av.getChildren().addAll(ci,ic);

        Label name=new Label(w[0]); name.setFont(Font.font("Arial",FontWeight.BOLD,16)); name.setTextFill(Color.WHITE);

        // Specialty pill
        HBox spcPill=new HBox(); spcPill.setAlignment(Pos.CENTER); spcPill.setPadding(new Insets(4,14,4,14));
        spcPill.setStyle("-fx-background-color:"+w[3]+"33;-fx-background-radius:20;");
        Label spcL=new Label(w[1]); spcL.setFont(Font.font("Arial",FontWeight.BOLD,12)); spcL.setTextFill(Color.web(w[3]));
        spcPill.getChildren().add(spcL);

        // Rating
        Label rating=new Label(w[6]); rating.setFont(Font.font("Arial",13));

        // Rate + jobs row
        HBox infoRow=new HBox(16); infoRow.setAlignment(Pos.CENTER);
        Label rateL=new Label("💰 "+w[2]); rateL.setFont(Font.font("Arial",FontWeight.BOLD,13)); rateL.setTextFill(Color.web(w[3]));
        Label jobsL=new Label("✅ "+w[5]); jobsL.setFont(Font.font("Arial",12)); jobsL.setTextFill(Color.web("#8888bb"));
        infoRow.getChildren().addAll(rateL,jobsL);

        // Available badge
        HBox badge=new HBox(6); badge.setAlignment(Pos.CENTER);
        Circle dot=new Circle(5,Color.web("#43e97b"));
        Label avL=new Label("Available Now"); avL.setFont(Font.font("Arial",FontWeight.BOLD,12)); avL.setTextFill(Color.web("#43e97b"));
        badge.getChildren().addAll(dot,avL);

        card.getChildren().addAll(av,name,spcPill,rating,infoRow,badge);
        return card;
    }

    // ── HISTORY ──────────────────────────────────────────────────────────────
    private ScrollPane buildHistory() {
        VBox page = page();
        page.getChildren().add(pageHeader("📜","History","Full activity log — Observer Pattern in action"));

        // Summary stats row
        ObservableList<String> allLogs=FXCollections.observableArrayList();
        allLogs.addAll(notificationService.getAllNotifications());
        allLogs.addAll(historyData);

        long booked    = allLogs.stream().filter(l->l.contains("✅")||l.contains("Booked")).count();
        long completed = allLogs.stream().filter(l->l.contains("✔")||l.contains("Completed")).count();
        long cancelled = allLogs.stream().filter(l->l.contains("❌")||l.contains("Cancelled")).count();
        long undone    = allLogs.stream().filter(l->l.contains("↩")||l.contains("Undo")).count();

        HBox statsRow = new HBox(16,
            histStat("📋","Total Events",  String.valueOf(allLogs.size()), "#667eea","#764ba2"),
            histStat("✅","Booked",        String.valueOf(booked),         "#43e97b","#00c9a7"),
            histStat("🎉","Completed",     String.valueOf(completed),      "#4facfe","#00f2fe"),
            histStat("❌","Cancelled",     String.valueOf(cancelled),      "#f093fb","#f5576c"),
            histStat("↩","Undone",         String.valueOf(undone),         "#f7971e","#ffd200")
        );
        page.getChildren().add(statsRow);

        // Log card
        VBox logCard = card(); VBox.setVgrow(logCard,Priority.ALWAYS);
        logCard.getChildren().add(cardTitle("🔔  Activity Log  —  Observer Pattern"));

        if(allLogs.isEmpty()) {
            VBox empty=new VBox(12); empty.setAlignment(Pos.CENTER); empty.setPadding(new Insets(40));
            Label ei=new Label("📭"); ei.setFont(Font.font(48));
            Label et=new Label("No activity yet"); et.setFont(Font.font("Arial",FontWeight.BOLD,18)); et.setTextFill(Color.web("#555588"));
            Label es=new Label("Start by booking a service from the Requests page"); es.setFont(Font.font("Arial",13)); es.setTextFill(Color.web("#444466"));
            empty.getChildren().addAll(ei,et,es);
            logCard.getChildren().add(empty);
        } else {
            ScrollPane logScroll = new ScrollPane();
            VBox logList = new VBox(6);
            for(int i=allLogs.size()-1;i>=0;i--) {
                String log=allLogs.get(i);
                HBox row=new HBox(14); row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(14,18,14,18));
                row.setStyle("-fx-background-color:"+(i%2==0?"#16163a":"#1a1a3e")+";-fx-background-radius:10;");
                String color=log.contains("✅")||log.contains("✔")||log.contains("Complet")?"#43e97b":
                             log.contains("❌")||log.contains("Cancel")?"#f5576c":
                             log.contains("↩")||log.contains("Undo")?"#f7971e":"#667eea";
                Rectangle bar=new Rectangle(5,40); bar.setFill(Color.web(color)); bar.setArcWidth(5); bar.setArcHeight(5);
                Label num=new Label(String.valueOf(allLogs.size()-i));
                num.setFont(Font.font("Arial",FontWeight.BOLD,12)); num.setTextFill(Color.web("#444477")); num.setMinWidth(28);
                Label logL=new Label(log); logL.setFont(Font.font("Arial",13)); logL.setTextFill(Color.web("#ccccee")); logL.setWrapText(true);
                HBox.setHgrow(logL,Priority.ALWAYS);
                row.getChildren().addAll(bar,num,logL);
                logList.getChildren().add(row);
            }
            logScroll.setContent(logList);
            logScroll.setFitToWidth(true);
            logScroll.setStyle("-fx-background:#16163a;-fx-background-color:#16163a;");
            logScroll.setPrefHeight(420);
            VBox.setVgrow(logScroll,Priority.ALWAYS);
            logCard.getChildren().add(logScroll);
        }
        page.getChildren().add(logCard);
        return wrap(page);
    }

    private VBox histStat(String icon,String label,String value,String c1,String c2) {
        VBox card=new VBox(6); card.setAlignment(Pos.CENTER); card.setPadding(new Insets(18,10,18,10));
        card.setBackground(new Background(new BackgroundFill(
            new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.web(c1)),new Stop(1,Color.web(c2))),
            new CornerRadii(12),Insets.EMPTY)));
        HBox.setHgrow(card,Priority.ALWAYS);
        DropShadow s=new DropShadow(); s.setColor(Color.web(c1+"55")); s.setRadius(10); s.setOffsetY(4); card.setEffect(s);
        Label ic=new Label(icon); ic.setFont(Font.font(22));
        Label vl=new Label(value); vl.setFont(Font.font("Arial",FontWeight.BOLD,28)); vl.setTextFill(Color.WHITE);
        Label ll=new Label(label); ll.setFont(Font.font("Arial",11)); ll.setTextFill(Color.web("#ffffff99"));
        card.getChildren().addAll(ic,vl,ll);
        return card;
    }

    // ── UI HELPERS ───────────────────────────────────────────────────────────
    private VBox page() {
        VBox p=new VBox(20); p.setPadding(new Insets(30,30,30,30)); p.setStyle("-fx-background-color:#0d0d1a;"); return p;
    }
    private ScrollPane wrap(VBox page) {
        ScrollPane s=new ScrollPane(page); s.setFitToWidth(true);
        s.setStyle("-fx-background:#0d0d1a;-fx-background-color:#0d0d1a;"); return s;
    }
    private VBox card() {
        VBox c=new VBox(14); c.setPadding(new Insets(24));
        c.setStyle("-fx-background-color:#16163a;-fx-background-radius:16;");
        DropShadow d=new DropShadow(); d.setColor(Color.web("#00000055")); d.setRadius(20); c.setEffect(d); return c;
    }
    private Label cardTitle(String t) {
        Label l=new Label(t); l.setFont(Font.font("Arial",FontWeight.BOLD,16)); l.setTextFill(Color.WHITE); return l;
    }
    private HBox pageHeader(String icon,String title,String sub) {
        VBox b=new VBox(5);
        Label t=new Label(icon+"  "+title); t.setFont(Font.font("Arial",FontWeight.BOLD,28)); t.setTextFill(Color.WHITE);
        Label s=new Label(sub); s.setFont(Font.font("Arial",14)); s.setTextFill(Color.web("#8888bb"));
        b.getChildren().addAll(t,s);
        HBox h=new HBox(b); h.setAlignment(Pos.CENTER_LEFT); return h;
    }
    private VBox stat(String icon,String label,Label val,String c1,String c2) {
        VBox card=new VBox(8); card.setAlignment(Pos.CENTER); card.setPadding(new Insets(22,16,22,16));
        card.setBackground(new Background(new BackgroundFill(
            new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.web(c1)),new Stop(1,Color.web(c2))),
            new CornerRadii(16),Insets.EMPTY)));
        HBox.setHgrow(card,Priority.ALWAYS);
        DropShadow d=new DropShadow(); d.setColor(Color.web(c1+"66")); d.setRadius(14); d.setOffsetY(5); card.setEffect(d);
        Label ic=new Label(icon); ic.setFont(Font.font(28));
        val.setFont(Font.font("Arial",FontWeight.BOLD,38)); val.setTextFill(Color.WHITE);
        Label lb=new Label(label); lb.setFont(Font.font("Arial",13)); lb.setTextFill(Color.web("#ffffffaa"));
        card.getChildren().addAll(ic,val,lb); return card;
    }
    private Label lbl0() { return new Label("0"); }
    private TextField field(String prompt, double width) {
        TextField f=new TextField(); f.setPromptText(prompt); f.setPrefWidth(width); f.setStyle(fs()); return f;
    }
    private ComboBox<String> combo(String[] items, String prompt, double width) {
        ComboBox<String> cb=new ComboBox<>(); cb.getItems().addAll(items);
        cb.setPromptText(prompt); cb.setPrefWidth(width); cb.setStyle(fs()); return cb;
    }
    private CheckBox chk(String t) {
        CheckBox c=new CheckBox(t); c.setTextFill(Color.web("#ccccee")); c.setFont(Font.font("Arial",13)); return c;
    }
    private Button bigBtn(String t,String c1,String c2) {
        Button b=new Button(t); b.setFont(Font.font("Arial",FontWeight.BOLD,15)); b.setTextFill(Color.WHITE);
        b.setPadding(new Insets(13,26,13,26));
        b.setStyle("-fx-background-color:linear-gradient(to right,"+c1+","+c2+");-fx-background-radius:12;-fx-cursor:hand;");
        b.setOnMouseEntered(e->b.setOpacity(0.85)); b.setOnMouseExited(e->b.setOpacity(1)); return b;
    }
    private Button midBtn(String t,String c1,String c2) {
        Button b=new Button(t); b.setFont(Font.font("Arial",FontWeight.BOLD,13)); b.setTextFill(Color.WHITE);
        b.setPadding(new Insets(10,20,10,20));
        b.setStyle("-fx-background-color:linear-gradient(to right,"+c1+","+c2+");-fx-background-radius:10;-fx-cursor:hand;");
        b.setOnMouseEntered(e->b.setOpacity(0.85)); b.setOnMouseExited(e->b.setOpacity(1)); return b;
    }
    private String fs() {
        return "-fx-background-color:#0d0d1a;-fx-text-fill:white;-fx-prompt-text-fill:#555588;" +
               "-fx-border-color:#2a2a50;-fx-border-radius:10;-fx-background-radius:10;-fx-font-size:13;-fx-padding:10;";
    }
    private TableColumn<ServiceRequest,String> tc(String name,String prop,double w) {
        TableColumn<ServiceRequest,String> col=new TableColumn<>(name);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setMinWidth(w);
        col.setCellFactory(c->new TableCell<>(){
            protected void updateItem(String item,boolean empty){
                super.updateItem(item,empty);
                if(empty||item==null){setText(null);setStyle("-fx-background-color:#16163a;");return;}
                setText(item); setStyle("-fx-text-fill:#ddddff;-fx-font-size:13;-fx-background-color:#16163a;");
            }
        }); return col;
    }
    private HBox statusPill(String status) {
        HBox pill=new HBox(); pill.setAlignment(Pos.CENTER); pill.setPadding(new Insets(4,12,4,12));
        pill.setStyle("-fx-background-color:"+sc(status)+"33;-fx-background-radius:12;");
        Label l=new Label(se(status)+" "+status); l.setFont(Font.font("Arial",FontWeight.BOLD,11)); l.setTextFill(Color.web(sc(status)));
        pill.getChildren().add(l); return pill;
    }
    private String sc(String s) {
        switch(s){case "PENDING":return "#FFA500";case "ASSIGNED":return "#4facfe";
            case "IN_PROGRESS":return "#f093fb";case "COMPLETED":return "#43e97b";
            case "CANCELLED":return "#f5576c";default:return "#8888bb";}
    }
    private String se(String s) {
        switch(s){case "PENDING":return "⏳";case "ASSIGNED":return "⚡";
            case "IN_PROGRESS":return "🔄";case "COMPLETED":return "✅";
            case "CANCELLED":return "❌";default:return "•";}
    }
    private void refreshAll() {
        tableData.setAll(db.getAllRequests()); updateStats();
    }
    private void updateStats() {
        if(totalLbl==null) return;
        List<ServiceRequest> all=db.getAllRequests();
        totalLbl.setText(String.valueOf(all.size()));
        assignedLbl.setText(String.valueOf(all.stream().filter(r->r.getStatus().equals("ASSIGNED")||r.getStatus().equals("IN_PROGRESS")).count()));
        completedLbl.setText(String.valueOf(all.stream().filter(r->r.getStatus().equals("COMPLETED")).count()));
        cancelledLbl.setText(String.valueOf(all.stream().filter(r->r.getStatus().equals("CANCELLED")).count()));
    }
    private void showToast(String message,String color) {
        Stage toast=new Stage(); toast.initOwner(primaryStage); toast.setResizable(false);
        toast.initStyle(javafx.stage.StageStyle.TRANSPARENT);
        VBox box=new VBox(10); box.setAlignment(Pos.CENTER); box.setPadding(new Insets(28,44,28,44));
        box.setMinWidth(400); box.setStyle("-fx-background-color:"+color+";-fx-background-radius:18;");
        DropShadow ds=new DropShadow(); ds.setColor(Color.web("#000000aa")); ds.setRadius(30); box.setEffect(ds);
        Label ic=new Label(toastIcon(message)); ic.setFont(Font.font(38));
        Label msg=new Label(message); msg.setTextFill(Color.WHITE); msg.setFont(Font.font("Arial",FontWeight.BOLD,17));
        msg.setWrapText(true); msg.setAlignment(Pos.CENTER);
        box.getChildren().addAll(ic,msg);
        Scene sc=new Scene(box); sc.setFill(Color.TRANSPARENT); toast.setScene(sc);
        toast.setX(primaryStage.getX()+primaryStage.getWidth()/2-200);
        toast.setY(primaryStage.getY()+primaryStage.getHeight()/2-80);
        toast.show();
        FadeTransition fi=new FadeTransition(javafx.util.Duration.millis(250),box);
        fi.setFromValue(0); fi.setToValue(1); fi.play();
        PauseTransition pt=new PauseTransition(javafx.util.Duration.seconds(2.2));
        pt.setOnFinished(e->{
            FadeTransition fo=new FadeTransition(javafx.util.Duration.millis(350),box);
            fo.setFromValue(1); fo.setToValue(0); fo.setOnFinished(ev->toast.close()); fo.play();
        }); pt.play();
    }
    private String toastIcon(String m) {
        if(m.contains("Booked")||m.contains("✅")) return "✅";
        if(m.contains("Complet")||m.contains("🎉"))return "🎉";
        if(m.contains("Cancel")||m.contains("❌")) return "❌";
        if(m.contains("Undo")  ||m.contains("↩")) return "↩️";
        return "⚠️";
    }
    public static void main(String[] args) { launch(args); }
}

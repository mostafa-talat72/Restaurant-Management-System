package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.CategoryRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductStatusRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Default menu products (bilingual), inserted on startup only while the table
// is empty, and linked to the ACTIVE product status. Categories
// (CategorySeeder at @Order(7)) and statuses (ProductStatusSeeder at @Order(8))
// must already exist; a product whose category is missing is skipped instead
// of failing startup. Source data: final-project-911/sqlfiles/2.Products.sql.
@Component
@Order(9)
@RequiredArgsConstructor
public class ProductSeeder implements CommandLineRunner {

    private final ProductRepo productRepo;
    private final CategoryRepo categoryRepo;
    private final ProductStatusRepo productStatusRepo;

    private record SeedProduct(String nameEn, String nameAr, String descriptionEn,
                               String descriptionAr, BigDecimal price, String image,
                               String categoryEn) {
    }

    private static final List<SeedProduct> SEED_PRODUCTS = List.of(
            new SeedProduct("Dissolved Kebab", "كبدة مدفونة", "In a large bowl, mix the minced meat with the flour, all spices, garlic, egg and the dissolved MAGGIآ® Chicken Bouillon cubes until a well-combined mixture forms. Divide the mixture into small equal size balls", "تُخلط اللحمة المفرومة مع الدقيق والبهارات والثوم والبيض ومكعبات مرق الدجاج حتى يتكون خليط متجانس، ثم تُشكّل كرات صغيرة متساوية.", new BigDecimal("50"), "foods/dissolvedkebab.jpg", "Foods"),
            new SeedProduct("Rice with Meat", "أرز باللحم", "In a large skillet, cook beef and garlic over medium heat 6-8 minutes or until beef is no longer pink, breaking up beef into crumbles. Meanwhile, in a small bowl, mix brown sugar, soy sauce, oil and seasonings.", "يُطهى اللحم البقري مع الثوم على نار متوسطة من 6 إلى 8 دقائق حتى ينضج، وفي نفس الوقت يُحضّر خليط السكر البني والصويا والزيوت والبهارات.", new BigDecimal("60"), "foods/ricewithmeat.jpg", "Foods"),
            new SeedProduct("Rice", "أرز", "Rice is the seed of the grass species Oryza sativa (Asian rice) or less commonly Oryza glaberrima (African rice). As a cereal grain, it is the most widely consumed staple food for a large part of the world's human population, especially in Asia and Africa", "الأرز هو بذور نبتة Oryza sativa، وهو من أكثر الأغذية الأساسية انتشارًا في العالم خاصة في آسيا وأفريقيا.", new BigDecimal("40"), "foods/rice.jpg", "Foods"),
            new SeedProduct("Sausage", "سجق", "A sausage is a type of meat product usually made from ground meat, often pork, beef, or poultry, along with salt, spices and other flavourings. Other ingredients such as grains or breadcrumbs may be included as fillers or extenders. Some sausages include other ingredients for flavour", "السجق منتج لحوم يُصنع عادة من اللحم المفروم مع الملح والبهارات، وقد يشمل مكونات أخرى مثل الحبوب أو البقسماط.", new BigDecimal("45"), "foods/sausage.jpg", "Foods"),
            new SeedProduct("Okra with Meat", "بامية باللحم", "Bring to a boil; season with additional salt. Return the beef to the pot and add the okra. Reduce the heat to low and simmer until the okra is tender", "يُغلى الخليط مع إضافة الملح، ثم تُعاد اللحمة إلى القدر وتُضاف البامية وتُترك على نار هادئة حتى تنضج تمامًا.", new BigDecimal("30"), "foods/okrawithmeat.jpg", "Foods"),
            new SeedProduct("Potatoes with Meat", "بطاطس باللحم", "How to Make Ground Beef and Potatoes. Lean Ground Beef. The flavorful and scrumptious meat for this dish. Potatoes. Tender cubed potatoes are a slam dunk pairing with the ground beef. Red Bell Pepper. Adds a touch of color, freshness, and sweetness. Worcestershire Sauce. Dijon Mustard. Spices. Hot Sauce.", "لحم بقري مفروم متبل مع بطاطس مكعبة طرية وفلفل أحمر حلو وصلصة ورشسترشاير وديجون وتوابل حارة.", new BigDecimal("30"), "foods/potatoeswithmeat.jpg", "Foods"),
            new SeedProduct("Diffrent Greens", "خضروات مشكلة", "Different greens have different nutrients, and, generally speaking, a leaf has more nutrients the darker it is in color. We've got recipe ideas for you, too, so", "تختلف الخضروات الورقية في قيمتها الغذائية، وكلما كان لون الورقة أغمق زادت فوائدها، ولدينا هنا وصفات متنوعة بها.", new BigDecimal("30"), "foods/diffrentgreens.jpg", "Foods"),
            new SeedProduct("Mombar", "ممبار", "Find mombar stock images in HD and millions of other royalty-free stock photos, illustrations and vectors in the Shutterstock collection.", "ممبار: صور عالية الجودة وخالية من حقوق الملكية لهذا الطبق التقليدي الشهير.", new BigDecimal("40"), "foods/mombar.jpg", "Foods"),
            new SeedProduct("Grilled Chicken", "دجاج مشوي", "Preheat grill to medium high heat. Place chicken on the grill for 7-8 minutes. Flip over and cook an additional 7-8 minutes or until no pink remains", "يُشوى الدجاج على نار متوسطة عالية من 7 إلى 8 دقائق لكل جهة مع التقليب مرة إضافية حتى ينضج تمامًا.", new BigDecimal("30"), "foods/grilledchicken.jpg", "Foods"),
            new SeedProduct("Kofta", "كفتة", "Kofta is a family of meatball or meatloaf dishes found in the Indian subcontinent, South Caucasian, Middle Eastern, Balkan, and Central Asian cuisines.", "الكفتة عائلة أطباق من كرات لحم أو رغيف لحم في مطابخ شبه القارة الهندية والقوقاز والشرق الأوسط والبلقان وآسيا الوسطى.", new BigDecimal("70"), "foods/kofta.jpg", "Foods"),
            new SeedProduct("Liver", "كبدة", "Eat food with fiber: Fiber helps your liver work at an optimal level. Fruits, vegetables, whole grain breads, rice and cereals can take care of your body's fiber needs", "تناول الألياف يساعد الكبد على العمل بأفضل مستوى، والفواكه والخضروات والأرز والحبوب الكاملة من أفضل أصدقائه.", new BigDecimal("75"), "foods/liver.jpg", "Foods"),
            new SeedProduct("Beef Burger", "برجر لحم بقري", "Get inspired by our juicy beef burgers. Pack your mince patties with spices from around the world and stack your buns with cheese, bacon, lettuce and more", "برجر لحم بقري عصيري: تبّل أقراص اللحم بتوابل من حول العالم واملأ الخبز بالجبن والخس والمقدد.", new BigDecimal("50"), "foods/beefburger.jpg", "Foods"),
            new SeedProduct("Chicken Burger", "برجر دجاج", "Looking for the best chicken burger recipe? Whether you want to make chicken burgers for a summer BBQ, a family gathering", "تبحث عن أفضل وصفة برجر دجاج؟ جرّبها في حفلات الشواء الصيفية أو تجمعات العائلة والأصدقاء.", new BigDecimal("40"), "foods/chickenburger.jpg", "Foods"),
            new SeedProduct("Chicken Shawarma", "شاورما دجاج", "What is Chicken Shawarma? Traditional chicken shawarma is basically well-marinated chicken, layered on a vertical rotisserie or spit where it's slow-roasted for days--in its own juices and fat--until perfectly tender and extra flavorful", "شاورما الدجاج الأصلية: دجاج متبّل جيدًا ومكدّس على سيخ دوّار ويُشوى ببطء لساعات حتى ينضج في عصارته.", new BigDecimal("55"), "foods/chickenshawarma.jpg", "Foods"),
            new SeedProduct("Meat Shawarma", "شاورما لحم", "How to make beef shawarma: Step-by-step. Prepare the shawarma spices and marinade. Grab one large mixing bowl and mix together the shawarma", "طريقة عمل شاورما اللحم خطوة بخطوة: حضّر بهارات الشاورما والتتبيلة واخلطهما جيدًا في وعاء كبير.", new BigDecimal("25"), "foods/meatshawarma.jpg", "Foods"),
            new SeedProduct("Glee", "جلي", "Glee Wiki is a website that anyone can edit about the FOX TV show Glee, including Glee Club, cast, music, episodes, and more", "جلي: موقع ويكي يمكن لأي شخص التعديل عليه عن مسلسل Glee التلفزيوني الشهير وقصصه وأبطاله.", new BigDecimal("30"), "foods/glee.jpg", "Foods"),
            new SeedProduct("Lamb Feathers", "ريش ضأن", "The ad sees SBS newsreader Lee Lin Chin and other prominent Australians bringing Aussie expats home to eat lamb on Australia", "حملة إعلانية تجمع مذيعين أستراليين يقنعون المغتربين بالعودة إلى الوطن لتناول لحم الضأن.", new BigDecimal("40"), "foods/lambfeathers.jpg", "Foods"),
            new SeedProduct("Chicken Pizza", "بيتزا بالدجاج", "Ditch the sausage and pepperoni and use chopped, cooked chicken to on tonight's pizza. Using chicken is easy, economical", "اترك السجق والبيبروني واستخدم قطع الدجاج المفروم في بيتزا الليلة، فالدجاج سهل واقتصادي.", new BigDecimal("50"), "foods/chickenpizza.jpg", "Foods"),
            new SeedProduct("Mix Cheese Pizza", "بيتزا أجبان مشكلة", "Sauce: Combine pureed tomatoes, tomato paste, minced garlic, and basil. Spread onto prepared pizza dough. Top with sliced mozzarella cheese and bake", "الصلصة: طماطم مهروسة مع معجون الطماطم والثوم والريحان، تُوضع على العجينة وتُغطى بموتزاريلا وتُخبز.", new BigDecimal("60"), "foods/mixcheesepizza.jpg", "Foods"),
            new SeedProduct("Chicken Crepe", "كريب بالدجاج", "Sauce: Combine pureed tomatoes, tomato paste, minced garlic, and basil. Spread onto prepared pizza dough. Top with sliced mozzarella cheese and bake", "الصلصة: طماطم مهروسة مع معجون الطماطم والثوم والريحان، تُوضع على العجينة وتُغطى بموتزاريلا وتُخبز.", new BigDecimal("20"), "foods/chickencrepe.jpg", "Foods"),
            new SeedProduct("Kofta Crepe", "كريب بالكفتة", "Meat shawrma, kofta, sausage, chicken strips, crispy chicken and escalope pane. EGP 60.00. Amazing. Dynamite Crepe. Escalope pane, spicy escalope pane", "كريب بحشوة شاورما لحم وكفتة وسجق وشرائح دجاج مقرمشة وإسكالوب بانيه، تجربة غنية بالنكهات.", new BigDecimal("25"), "foods/koftacrepe.jpg", "Foods"),
            new SeedProduct("Orange Juice", "عصير برتقال", "Orange juice is a liquid extract of the orange tree fruit, produced by squeezing or reaming oranges. It comes in several different varieties, including blood orange, navel oranges, valencia orange", "عصير البرتقال مستخلص سائل من فاكهة شجرة البرتقال، ويوجد بأنواع متعددة مثل أبو سرة وفالينسيا.", new BigDecimal("30"), "cold-drinks/orangejuice.jpg", "Cold Drinks"),
            new SeedProduct("Apple Juice", "عصير تفاح", "Start by washing and then coring the apple to remove seeds. آ· 2. Add the apples to the pot and add enough water to just cover", "اغسل التفاح وأزل البذور، ثم ضعه في القدر مع ماء يكفي لتغطيته واتركه على النار.", new BigDecimal("35"), "cold-drinks/applejuice.jpg", "Cold Drinks"),
            new SeedProduct("Mango Juice", "عصير مانجو", "Wash mango thoroughly and chill. آ· If using organic mangoes, then you can use up the skin for added fiber. آ· Cut the mango to cubes", "اغسل المانجو جيدًا وبرّده، وإذا استخدمت مانجو عضوية يمكنك استعمال القشر لألياف إضافية، ثم قطّعه مكعبات.", new BigDecimal("20"), "cold-drinks/mangojuice.jpg", "Cold Drinks"),
            new SeedProduct("Kiwi Juice", "عصير كيوي", "Wash and clean Kiwi fruit. Cut them crosswise. In a blender, Add the scooped out kiwi pulp, and about 1/4th cup of sugar(or as desired), a pinch of salt and water. Transfer it to serving glasses by topping", "اغسل الكيوي ونظّفه وقطّعه عرضيًا، ثم اخلط اللب في الخلاط مع ربع كوب سكر ورشة ملح وماء.", new BigDecimal("40"), "cold-drinks/kiwijuice.jpg", "Cold Drinks"),
            new SeedProduct("Strawberry Juice", "عصير فراولة", "Wash strawberries, remove stem and cut into small pieces. ... Add strawberries, sugar and juice from lime (you can change the quantity", "اغسل الفراولة وأزل أعوادها وقطّعها صغيرًا، وأضف السكر وعصير الليمون واتركها حتى تطلق عصارتها.", new BigDecimal("35"), "cold-drinks/strawberryjuice.jpg", "Cold Drinks"),
            new SeedProduct("Pepsi", "بيبسي", "PepsiCo Goes Beyond. PepsiCo and Beyond Meat are joining forces in a new partnership. The goal? Dreaming up a range of snacks and beverages, all made", "تعاون بيبسيكو مع بيوند ميت لابتكار منتجات جديدة تجمع المشروبات الغازية والبدائل النباتية للحوم.", new BigDecimal("5"), "cold-drinks/pepsi.jpg", "Cold Drinks"),
            new SeedProduct("Rani", "راني", "Rani Float, the latest offering from Coca-Cola's global basket, now made in India with Indian fruits for the youth, has stepped in to offer", "راني فلوت، أحدث منتجات كوكاكولا المصنوعة من فواكه هندية حقيقية والمقدمة للشباب.", new BigDecimal("5"), "cold-drinks/rani.jpg", "Cold Drinks"),
            new SeedProduct("Mirnda", "ميراندا", "With Miranda Hart, Patricia Hodge, Tom Ellis, Sarah Hadland. Socially inept Miranda always gets into awkward situations; working in her joke shop with best", "ميراندا: مسلسل كوميدي بريطاني يدور حول بطلة خجولة اجتماعيًا تدير متجرها الخاص مع أصدقائها.", new BigDecimal("5"), "cold-drinks/mirnda.jpg", "Cold Drinks"),
            new SeedProduct("Schweppes", "شويبس", "Schweppes Tonic Water began in 1783 as the world's original soft drink. Its founder, Jacob Schweppe, was drawn to the new art of carbonating beverages", "بدأت مياه شويبس الغازية عام 1783 عندما أسسها ياكوب شويبي، وهي من أقدم علامات المشروبات في العالم.", new BigDecimal("5"), "cold-drinks/schweppes.jpg", "Cold Drinks"),
            new SeedProduct("Lemon Juice", "عصير ليمون", "What is lemon water? ... Share on Pinterest The vitamin C in lemons is a powerful antioxidant. Lemon water is simply the juice of lemons mixed", "ما هو ماء الليمون؟ فيتامين ج في الليمون مضاد قوي للأكسدة، وماء الليمون ببساطة ماء مخلوط بعصير الليمون.", new BigDecimal("15"), "cold-drinks/lemonjuice.jpg", "Cold Drinks"),
            new SeedProduct("Cinnamon Tea", "شاي بالقرفة", "The easiest way to make this beverage is to simply add 1 teaspoon (2.6 grams) of ground cinnamon to 1 cup (235 ml) of boiled water and stir.", "أسهل طريقة: أضف ملعقة صغيرة قرفة مطحونة إلى كوب ماء مغلي 235 مل وقلّب حتى يتجانس.", new BigDecimal("20"), "hot-drinks/cinnamontea.jpg", "Hot Drinks"),
            new SeedProduct("Tea", "شاي", "Tea is an aromatic beverage commonly prepared by pouring hot or boiling water over cured or fresh leaves of Camellia sinensis, an evergreen shrub native to China and East Asia. After water, it is the most widely consumed drink in the world.", "الشاي مشروب عطري يُحضّر بسكب الماء المغلي على أوراق الكاميليا الصينية، وهو المشروب الأكثر استهلاكًا في العالم بعد الماء.", new BigDecimal("20"), "hot-drinks/tea.jpg", "Hot Drinks"),
            new SeedProduct("Peppermint Tea", "شاي بالنعناع", "To make your own peppermint tea: Bring 2 cups of water to a boil. Turn off the heat and add a handful of torn peppermint leaves to the water. Cover and steep for 5 minutes. Strain the tea and drink.", "لتحضير شاي النعناع: اغلِ كوبين ماء، ارفعه عن النار، أضف حفنة أوراق نعناع ممزقة، غطِّ واتركه ثم صفّه واشربه.", new BigDecimal("10"), "hot-drinks/pepperminttea.jpg", "Hot Drinks"),
            new SeedProduct("Tea with Milk", "شاي بالحليب", "Explore the best types of tea that are traditionally enhanced with either milk and sugar or both, including some popular milk tea recipes.", "اكتشف أنواع الشاي التقليدية المُحسّنة بالحليب والسكر أو كليهما، ومنها وصفات شاي بالحليب الشهيرة.", new BigDecimal("20"), "hot-drinks/teawithmilk.jpg", "Hot Drinks"),
            new SeedProduct("Green Tea", "شاي أخضر", "Green tea has been shown to improve blood flow and lower cholesterol. A 2013 review of many studies found green tea helped prevent a range.", "أظهر الشاي الأخضر تحسين تدفق الدم وخفض الكوليسترول، ووجدت مراجعة عام 2013 فوائد صحية متعددة له.", new BigDecimal("25"), "hot-drinks/greentea.jpg", "Hot Drinks"),
            new SeedProduct("Black Coffee", "قهوة سوداء", "Nkosinathi Innocent Maphumulo (born 11 March 1976), better known by his stage name Black Coffee, is a South African DJ, record producer, singer.", "بلاك كوفي موسيقي ومنتج موسيقي جنوب أفريقي وُلد عام 1976 ويشتهر باسمه الفني بلاك كوفي.", new BigDecimal("30"), "hot-drinks/blackcoffee.jpg", "Hot Drinks"),
            new SeedProduct("Coffee with Hazelnuts", "قهوة بالبندق", "The blend of flavorsâ€”coffee, hazelnut and a bit of chocolateâ€”make this drink absolutely sensational. It is great for breakfast or brunch, but is also wonderful.", "مزيج القهوة والبندق وقليل من الشوكولاتة يجعل المشروب رائعًا ومناسبًا للإفطار أو الفطور المتأخر.", new BigDecimal("20"), "hot-drinks/coffeewithhazelnuts.jpg", "Hot Drinks"),
            new SeedProduct("French Coffee", "قهوة فرنسية", "Un dأ©ca is simply a decaffeinated version of espresso. As you can see, there are far less coffee variations in France than in Italy. I personally find French coffee much more bitter than Italian coffee.", "القهوة الفرنسية أخف أصناف القهوة كافيينًا من غيرها حول العالم، ويميل طعمها لأن يكون أقل مرارة.", new BigDecimal("5"), "hot-drinks/frenchcoffee.jpg", "Hot Drinks"),
            new SeedProduct("Turkish Coffee", "قهوة تركية", "Turkish coffee is very finely ground coffee brewed by boiling. Any coffee bean may be used; arabica varieties are considered best, but robusta or a blend.", "القهوة التركية تُحضّر من بن مطحون ناعم جدًا يُغلى على النار، ويمكن استخدام أي حبوب وأفضلها العربية.", new BigDecimal("10"), "hot-drinks/turkishcoffee.jpg", "Hot Drinks"),
            new SeedProduct("Plain Sahlab", "سحلب سادة", "Sahlab With Nuts. EGP 10.00. Plain Sahlab. EGP 8.00. Cappuccino. EGP 10.00. Mocha Latte. EGP 15.00. Hot Lemon. EGP 7.00. Latte. EGP 15.00. Nescafe Milk.", "سحلب سادة وكابتشينو وموكا لاتيه وليمون ساخن ونسكافيه بالحليب — قائمة أسعار متنوعة تبدأ من 7 جنيهات.", new BigDecimal("20"), "hot-drinks/plainsahlab.jpg", "Hot Drinks"),
            new SeedProduct("Sahlab with Nuts", "سحلب بالمكسرات", "AbuAuf Sahlab - 250 gm New. 40.00 EGP. This traditional Middle Eastern drink is a dessert by itself, it is rich, creamy and decadent. It's a cup that fills you with.", "سحلب أبو عوف بالمكسرات: مشروب تقليدي شرقي غني وكريمي وفاخر يعتبر حلوى بحد ذاته.", new BigDecimal("30"), "hot-drinks/sahlabwithnuts.jpg", "Hot Drinks"),
            new SeedProduct("Hot Chocolate", "هوت شوكليت", "Combine the cocoa, sugar and pinch of salt in a saucepan. Blend in the boiling water. Bring this mixture to an easy boil while you stir.", "اخلط الكاكاو والسكر ورشة ملح، ثم أضف الماء المغلي تدريجيًا مع التقليب حتى تتجانس الهوت شوكليت.", new BigDecimal("35"), "hot-drinks/hotchocolate.jpg", "Hot Drinks"),
            new SeedProduct("Milk Cinnamon", "حليب بالقرفة", "Place the milk and cinnamon bark in a small saucepan and heat almost to scalding; little bubbles should just begin forming around the perimeter.", "ضع الحليب وعود القرفة في قدر صغير وسخّنه حتى يسخن تقريبًا دون أن يغلي، مع ظهور فقاعات صغيرة على الأطراف.", new BigDecimal("30"), "hot-drinks/milkcinnamon.jpg", "Hot Drinks"),
            new SeedProduct("Forget", "فورجت", "Forget Juice. 9 likes. We know that life is limited edition so at Forget Juice, we creatively design products that express imagination.", "عصير فورجت: علامة مبدعة تصمم منتجات تعبّر عن الخيال، بشعار أن الحياة إصدار محدود.", new BigDecimal("20"), "hot-drinks/forget.jpg", "Hot Drinks"),
            new SeedProduct("Mint", "منت", "Take charge of your finances with Mint's online budget planner. Our free budget tracker helps you understand your spending for a brighter financial future.", "منت: تطبيق مجاني لإدارة التمويل الشخصي يساعدك على فهم مصروفاتك وتتبع ميزانيتك بوضوح.", new BigDecimal("40"), "hot-drinks/mint.jpg", "Hot Drinks"),
            new SeedProduct("Nescafe Milk", "نسكافيه بالحليب", "The Nestlأ© First Milk Partnership encourages and delivers environmental stewardship on every farm. In collaboration with the Game & Wildlife Conservation Trust.", "نسكافيه بالحليب: شراكة لتشجيع الإدارة البيئية والاستدامة في كل مزرعة لإنتاج الألبان.", new BigDecimal("50"), "hot-drinks/nescafemilk.jpg", "Hot Drinks"),
            new SeedProduct("Nescafe Black", "نسكافيه بلاك", "NESCAFأ‰ Black Roast is bursting with rich coffee flavour for the strongest start to your morning without having to add an extra spoonful. Specially selected.", "نسكافيه بلاك غني بنكهة قهوة قوية لأقوى بداية لصباحك، مصنوع من حبوب مختارة بعناية.", new BigDecimal("20"), "hot-drinks/nescafeblack.jpg", "Hot Drinks"),
            new SeedProduct("Strawberry Ice Cream", "آيس كريم فراولة", "Homemade Strawberry Ice Cream Tips & Tricks: In a large bowl, mix the strawberries with the sugar, honey, and lemon juice, and allow the mixture to sit about 15-20 minutes. The sugars and acid from the lemon juice will release the strawberry juices, making them softer.", "نصائح آيس كريم الفراولة المنزلي: اخلط الفراولة مع السكر والعسل وعصير الليمون واتركها 15 إلى 20 دقيقة حتى تطلق عصارتها.", new BigDecimal("30"), "sweets/strawberryicecream.jpg", "Sweets"),
            new SeedProduct("Chocolate Ice Cream", "آيس كريم شوكولاتة", "Get Chocolate Ice Cream Recipe from Food Network. ... Temper the cream mixture into the eggs and sugar by gradually adding small amounts.", "احصل على وصفة آيس كريم الشوكولاتة من فود نتورك، واخلط خليط الكريمة الساخن بالبيض تدريجيًا حتى يتجانس.", new BigDecimal("20"), "sweets/chocolateicecream.jpg", "Sweets"),
            new SeedProduct("Vanilla Ice Cream", "آيس كريم فانيليا", "Ingredients آ· 284ml carton double cream آ· 300ml full fat milk آ· 115g golden caster sugar آ· 1 vanilla pod آ· 3 large free-range egg yolks آ· have lots of ice cubes at the.", "المكونات: علبة كريمة مزدوجة 284 مل، حليب كامل الدسم 300 مل، سكر 115 جرام، قرنة فانيليا، 3 صفار بيض، وثلج مجروش.", new BigDecimal("20"), "sweets/vanillaicecream.jpg", "Sweets"),
            new SeedProduct("Mango Ice Cream", "آيس كريم مانجو", "Mixing mango puree to make mango ice cream. Gently fold the mango puree with whipped cream.", "اخلط هريس المانجو لعمل آيس كريم المانجو، ثم اطوِه برفق مع الكريمة المخفوقة.", new BigDecimal("30"), "sweets/mangoicecream.jpg", "Sweets"),
            new SeedProduct("Mix Ice Cream", "آيس كريم مشكل", "Suppliers, Manufacturers, Exporters & Importers. #oceanpower #soft ice cream mix #ice cream powder. Just when you thought GODIVA couldn't get any better.", "أشهر موردي ومصنعي خلطات الآيس كريم ومساحيق الخليط للاستخدام التجاري.", new BigDecimal("25"), "sweets/mixicecream.jpg", "Sweets"),
            new SeedProduct("Vanilla Milkshake", "ميلك شيك فانيليا", "Ingredients. 200g vanilla ice cream. 500ml semi-skimmed milk, or whole milk. 2 tsp vanilla extract. melted white chocolate and sprinkles.", "المكونات: 200 جرام آيس كريم فانيليا، 500 مل حليب نصف دسم، ملعقتان خلاصة فانيليا، وشوكولاتة بيضاء ذائبة.", new BigDecimal("35"), "sweets/vanillamilkshake.jpg", "Sweets"),
            new SeedProduct("Chocolate Milkshake", "ميلك شيك شوكولاتة", "Instructions. Combine milk, chocolate syrup and chocolate ice cream in a blender. Blend until smooth.", "الطريقة: اخلط شراب الشوكولاتة مع آيس كريم الشوكولاتة في الخلاط حتى يصبح القوام ناعمًا.", new BigDecimal("15"), "sweets/chocolatemilkshake.jpg", "Sweets"),
            new SeedProduct("Strawberry Milkshake", "ميلك شيك فراولة", "In a mixing bowl combine the sliced strawberries, sugar and vanilla extract and stir to combine well. Set aside and allow to macerate for at least 20 minutes.", "في وعاء كبير اخلط الفراولة مع السكر وعصير الليمون واتركها لتنضج وتطلق عصارتها.", new BigDecimal("30"), "sweets/strawberrymilkshake.jpg", "Sweets"),
            new SeedProduct("Tahina", "طحينة", "Tahini /tة™ثˆhiثگni, tة‘ثگ-/ or tahina /-nة™/ is a Middle Eastern condiment made from toasted ground hulled sesame. It is served by itself (as a dip) or as a major", "الطحينة هي معجون شرق أوسطي يُصنع من السمسم المحمص المقشر، وتُقدّم كصلصة تغميس أو أساس لأطباق كثيرة.", new BigDecimal("20"), "other-foods/tahina.jpg", "Other Foods"),
            new SeedProduct("Potatos", "بطاطس", "The potato is a root vegetable native to the Americas, a starchy tuber of the plant Solanum tuberosum, and the plant itself is a perennial in the nightshade family", "البطاطس خضار جذري موطنه الأمريكتين، وهي درنة نشوية من نبتة Solanum tuberosum وتُزرع في كل أنحاء العالم.", new BigDecimal("40"), "other-foods/potatos.jpg", "Other Foods"),
            new SeedProduct("Pickled", "مخلل", "Pickling is the process of preserving or extending the shelf life of food by either anaerobic fermentation in brine or immersion in vinegar. The pickling procedure typically affects the food's texture, taste and flavor. The resulting food is called a pickle, or, to prevent ambiguity, prefaced with pickled", "التخليل حفظ الأطعمة بالتخمير اللاهوائي في محلول ملحي أو الخل، ويضفي على الطعام نكهة وقوامًا مميزين.", new BigDecimal("40"), "other-foods/pickled.jpg", "Other Foods"),
            new SeedProduct("Mineral Water", "مياه معدنية", "Mineral water is water from a mineral spring that contains various minerals, such as salts and sulfur compounds. Mineral water may usually be still or sparkling (carbonated/effervescent) according to the presence or absence of added gases", "المياه المعدنية ماء طبيعي من نبع يحتوي على معادن وأملاح وكبريت بأتركيزات مختلفة.", new BigDecimal("40"), "other-foods/mineralwater.jpg", "Other Foods")
    );

    @Override
    public void run(String... args) {
        ProductStatus active = productStatusRepo.findByCode("ACTIVE").orElse(null);

        if (productRepo.count() > 0) {
            // Products seeded before statuses existed have STATUS_ID null;
            // backfill them to ACTIVE once, existing statuses stay untouched.
            if (active != null) {
                productRepo.findAll().stream()
                        .filter(product -> product.getStatus() == null)
                        .forEach(product -> {
                            product.setStatus(active);
                            productRepo.save(product);
                        });
            }
            return;
        }

        Map<String, Category> categoriesByEn = new HashMap<>();
        categoryRepo.findAll().forEach(category ->
                categoriesByEn.put(category.getName().get("en"), category));

        for (SeedProduct seed : SEED_PRODUCTS) {
            Category category = categoriesByEn.get(seed.categoryEn());
            if (category == null) {
                continue;
            }
            Product product = new Product();
            product.setName(Map.of("en", seed.nameEn(), "ar", seed.nameAr()));
            product.setDescription(Map.of("en", seed.descriptionEn(), "ar", seed.descriptionAr()));
            product.setPrice(seed.price());
            product.setImage(seed.image());
            product.setCategory(category);
            product.setStatus(active);
            productRepo.save(product);
        }
    }
}

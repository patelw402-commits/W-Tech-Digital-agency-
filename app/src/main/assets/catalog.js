// Configure the agency's own WhatsApp number in international digits before distribution.
const agencyWhatsApp = "";
const packages = {
  website: {name:"Website", icon:"◎", fee:"From ₹4,999", details:"Business website from ₹9,999 · E-commerce from ₹14,999"},
  android: {name:"Android App", icon:"▣", fee:"From ₹19,999", details:"A branded Android app for your customers"},
  combo: {name:"Website + App", icon:"▱", fee:"Custom quote", details:"A website and Android app for one business"}
};
// Each demo includes a sample customer interaction and an owner-side feature.
const designs = [
  ["bakery","Sweet Bite","Bakery","Fresh cakes, baked to order.","Choose a cake",["Chocolate truffle","Pineapple cream","Black forest"],"Cake orders","Delivery slots"],
  ["salon","Glow Studio","Salon","Find time for a little self-care.","Choose a service",["Haircut","Bridal makeup","Facial"],"Appointment calendar","Stylist selection"],
  ["mobile","Pocket Care","Mobile shop","Book a repair for your phone.","Choose a repair",["Screen replacement","Battery change","Speaker repair"],"Repair status updates","Exchange requests"],
  ["grocery","Fresh Basket","Grocery","Your neighbourhood grocery shelf.","Choose a department",["Fresh produce","Daily essentials","Household"],"Stock management","Delivery tracking"],
  ["college","Campus Desk","College","Explore courses and admissions.","Explore a course",["Arts","Commerce","Science"],"Admission enquiries","Student notices"],
  ["property","City Homes","Real estate","Find a place to call home.","Choose a property",["2 BHK apartment","Family villa","Residential plot"],"Property listings","Site visit booking"],
  ["food","Spice Table","Restaurant","Discover the house favourites.","Explore the menu",["Veg thali","Paneer tikka","Biryani"],"Menu management","Table reservations"],
  ["fitness","Pulse Club","Gym","Make space for your next workout.","Choose a class",["Strength","Yoga","Cardio"],"Class timetable","Membership reminders"],
  ["fashion","Thread House","Fashion","Browse the latest collection.","Explore a collection",["Festive wear","Casual wear","Accessories"],"Product catalogue","Size selection"],
  ["tuition","Bright Class","Coaching","Find your next learning batch.","Choose a batch",["MPSC foundation","Spoken English","Computer basics"],"Batch management","Demo class booking"]
].map(([id,name,industry,headline,action,options,admin,extra])=>({id,name,industry,headline,action,options,admin,extra}));

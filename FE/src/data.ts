import { Bike, InspectionItem, SystemActivity, PlatformKPI, ListingDraft, Order } from './types';

export const INITIAL_BIKES: Bike[] = [
  {
    id: 'bike-101',
    name: 'Specialized S-Works Tarmac SL7',
    brand: 'Specialized',
    modelYear: 2023,
    price: 8400,
    originalPrice: 12500,
    condition: 'Pristine',
    frameSize: '54 cm',
    weight: '6.8 kg',
    frameMaterial: 'FACT 12r Carbon',
    groupset: 'Shimano Dura-Ace Di2 R9200',
    wheelset: 'Roval Rapide CLX II',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 11-30t',
    image: 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&q=80&w=800',
    additionalImages: [
      'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=400',
      'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=400',
      'https://images.unsplash.com/photo-1571068316344-75bc76f77891?auto=format&fit=crop&q=80&w=400'
    ],
    isVerified: true,
    sellerName: 'Marco Bianchi',
    sellerAvatar: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200',
    location: 'Milan, IT',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Pristine',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'This is an absolute race weapon. Barely ridden for 300km, the S-Works Tarmac SL7 is fully optimized with Dura-Ace Di2 and R9200. Cleaned and serviced professionally weekly. No scratches, frame is wrapped with transparent protection.'
  },
  {
    id: 'bike-102',
    name: 'Canyon Aeroad CF SLX 8 AXS',
    brand: 'Canyon',
    modelYear: 2022,
    price: 6200,
    originalPrice: 8900,
    condition: 'Like New',
    frameSize: 'M (56 cm)',
    weight: '7.3 kg',
    frameMaterial: 'Canyon Carbon',
    groupset: 'SRAM Force eTap AXS',
    wheelset: 'DT Swiss ARC 1400 Dicut',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 10-33t',
    image: 'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=800',
    additionalImages: [
      'https://images.unsplash.com/photo-1571068316344-75bc76f77891?auto=format&fit=crop&q=80&w=400'
    ],
    isVerified: true,
    sellerName: 'Helena Vance',
    sellerAvatar: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&q=80&w=200',
    location: 'Freiburg, DE',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Excellent',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'The ultimate aerodynamic machine. Fitted with integrated power meter. Fully inspected by Canyon Germany prior to listing. Original box and charger included.'
  },
  {
    id: 'bike-103',
    name: 'Trek Madone SLR 9 Gen 7',
    brand: 'Trek',
    modelYear: 2024,
    price: 11500,
    originalPrice: 14300,
    condition: 'Pristine',
    frameSize: '56 cm',
    weight: '7.1 kg',
    frameMaterial: '800 Series OCLV Carbon',
    groupset: 'SRAM RED eTap AXS (Gen 2)',
    wheelset: 'Bontrager Aeolus RSL 51',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 10-28t',
    image: 'https://images.unsplash.com/photo-1571068316344-75bc76f77891?auto=format&fit=crop&q=80&w=800',
    additionalImages: [
      'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=400'
    ],
    isVerified: true,
    sellerName: 'John Fletcher',
    sellerAvatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200',
    location: 'London, UK',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Pristine',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'Trek’s flagship aerodynamic sprint bike with IsoFlow technology. Only active for 1 month of outdoor riding. Comes with receipt and manufacturer warranty.'
  },
  {
    id: 'bike-104',
    name: 'Canyon Spectral CF 8',
    brand: 'Canyon',
    modelYear: 2023,
    price: 3200,
    originalPrice: 4700,
    condition: 'Excellent',
    frameSize: 'L',
    weight: '14.4 kg',
    frameMaterial: 'Spectral Carbon Frame',
    groupset: 'Shimano Deore XT M8100',
    wheelset: 'DT Swiss XM1700',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 10-51t',
    image: 'https://images.unsplash.com/photo-1502744688674-c619d1586c9e?auto=format&fit=crop&q=80&w=800',
    additionalImages: [],
    isVerified: true,
    sellerName: 'Lukas Miller',
    sellerAvatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200',
    location: 'Innsbruck, AT',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Excellent',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'Perfect trail/enduro bike. Shimano XT shifting is smooth and immediate. Minor rub marks near chainstay, otherwise spotless. Upgraded Renthal handlebars included.'
  },
  {
    id: 'bike-105',
    name: 'Specialized Tarmac SL7 Expert',
    brand: 'Specialized',
    modelYear: 2022,
    price: 4850,
    originalPrice: 6500,
    condition: 'Excellent',
    frameSize: '52 cm',
    weight: '7.6 kg',
    frameMaterial: 'FACT 10r Carbon',
    groupset: 'SRAM Rival eTap AXS',
    wheelset: 'Roval C 38 Carbon',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 10-36t',
    image: 'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=800',
    additionalImages: [],
    isVerified: true,
    sellerName: 'Alisha Kim',
    sellerAvatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200',
    location: 'Denver, US',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Great',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'Stunning Ultegra-tier Rival AXS wireless shifting. Exceptional condition. Perfect climber and aerodynamically active frame.'
  },
  {
    id: 'bike-106',
    name: 'Trek Domane SL 6 Gen 4',
    brand: 'Trek',
    modelYear: 2023,
    price: 4100,
    originalPrice: 5200,
    condition: 'Like New',
    frameSize: '58 cm',
    weight: '8.9 kg',
    frameMaterial: '500 Series OCLV Carbon',
    groupset: 'Shimano 105 Di2 R7150',
    wheelset: 'Bontrager Paradigm Comp 25',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 11-34t',
    image: 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&q=80&w=800',
    additionalImages: [],
    isVerified: true,
    sellerName: 'Gary Stewart',
    sellerAvatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&q=80&w=200',
    location: 'Seattle, US',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Excellent',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'Trek’s flagship endurance machine. IsoSpeed decoupling isolates rough patches. Beautiful deep red colorway.'
  },
  {
    id: 'bike-107',
    name: 'Giant Propel Advanced Pro 1',
    brand: 'Giant',
    modelYear: 2023,
    price: 5500,
    originalPrice: 7200,
    condition: 'Pristine',
    frameSize: 'L (58 cm)',
    weight: '7.5 kg',
    frameMaterial: 'Advanced Grade Carbon',
    groupset: 'SRAM Rival eTap AXS',
    wheelset: 'Giant SLR 1 50 Carbon',
    brakeType: 'Hydraulic Disc',
    cassette: '12-speed 10-30t',
    image: 'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=800',
    additionalImages: [],
    isVerified: false,
    sellerName: 'Nate Diaz',
    sellerAvatar: 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&q=80&w=200',
    location: 'Los Angeles, US',
    report: {
      frameIntegrity: 'Pass',
      drivetrain: 'Excellent',
      wheelset: 'True & Sharp',
      safetyCheck: 'Verified'
    },
    description: 'Aero race bike with dynamic carbon rims. Extremely stiff and fast out of the saddle.'
  }
];

export const INITIAL_INSPECTIONS: InspectionItem[] = [
  {
    id: 'insp-001',
    bikeModel: 'Pinarello Dogma F12 Dura-Ace',
    brand: 'Pinarello',
    seller: 'Marco Bianchi',
    dateSubmitted: 'June 05, 2026',
    status: 'Pending',
    thumbnail: 'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=150'
  }  ,
  {
    id: 'insp-002',
    bikeModel: 'Cervelo S5 Red eTap AXS',
    brand: 'Cervelo',
    seller: 'Julian Alaphilippe',
    dateSubmitted: 'June 05, 2026',
    status: 'In Progress',
    thumbnail: 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&q=80&w=150'
  },
  {
    id: 'insp-003',
    bikeModel: 'BMC Teammachine SLR01',
    brand: 'BMC',
    seller: 'Lara Croft',
    dateSubmitted: 'June 04, 2026',
    status: 'Flagged',
    thumbnail: 'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=150'
  },
  {
    id: 'insp-004',
    bikeModel: 'Colnago C68 Carbon',
    brand: 'Colnago',
    seller: 'Gaspard Ulliel',
    dateSubmitted: 'June 03, 2026',
    status: 'Completed',
    thumbnail: 'https://images.unsplash.com/photo-1571068316344-75bc76f77891?auto=format&fit=crop&q=80&w=150'
  },
  {
    id: 'insp-005',
    bikeModel: 'S-Works Epic World Cup',
    brand: 'Specialized',
    seller: 'Kate Courtenay',
    dateSubmitted: 'June 02, 2026',
    status: 'Completed',
    thumbnail: 'https://images.unsplash.com/photo-1502744688674-c619d1586c9e?auto=format&fit=crop&q=80&w=150'
  }
];

export const INITIAL_ACTIVITIES: SystemActivity[] = [
  {
    id: 'act-001',
    userName: 'David Miller',
    userAvatar: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=100',
    action: 'Listed new sports bike',
    targetItem: 'Merida Reacto 9000',
    status: 'Pending',
    time: '2 mins ago'
  },
  {
    id: 'act-002',
    userName: 'Samantha Smith',
    userAvatar: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=100',
    action: 'Approved inspection certificate',
    targetItem: 'Trek Madone SLR 9',
    status: 'Approved',
    time: '14 mins ago'
  },
  {
    id: 'act-003',
    userName: 'James Peterson',
    userAvatar: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&q=80&w=100',
    action: 'Flagged suspicious activity',
    targetItem: 'User "scambike_99"',
    status: 'Rejected',
    time: '45 mins ago'
  },
  {
    id: 'act-004',
    userName: 'Sven K.',
    userAvatar: 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&q=80&w=100',
    action: 'Completed escrow purchase',
    targetItem: 'Canyon Aeroad CF',
    status: 'Approved',
    time: '2 hours ago'
  }
];

export const INITIAL_KPIs: PlatformKPI = {
  activeListings: 1284,
  changeActive: 12.4,
  monthlyTransactions: '$428,520',
  changeTransactions: 18.2,
  flaggedUsers: 24,
  changeFlagged: -4.5
};

export const INITIAL_DRAFTS: ListingDraft[] = [
  {
    id: 'draft-1',
    name: 'Pinarello Dogma F12 Disk',
    brand: 'Pinarello',
    modelYear: '2022',
    price: '9200',
    condition: 'Excellent',
    frameSize: '55 cm',
    image: 'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=800',
    step: 1,
    completionPercentage: 75
  },
  {
    id: 'draft-2',
    name: 'Pivot Firebird Pro XT Carbon',
    brand: 'Pivot',
    modelYear: '2023',
    price: '5800',
    condition: 'Great',
    frameSize: 'L',
    image: 'https://images.unsplash.com/photo-1502744688674-c619d1586c9e?auto=format&fit=crop&q=80&w=800',
    step: 2,
    completionPercentage: 90
  }
];

export const INITIAL_ORDERS: Order[] = [
  {
    orderId: 'VT-88291',
    bike: {
      id: 'bike-order-1',
      name: 'Canyon Speedmax CF SLX 8',
      brand: 'Canyon',
      modelYear: 2023,
      price: 7850,
      condition: 'Pristine',
      frameSize: 'M',
      weight: '8.4 kg',
      frameMaterial: 'Canyon Carbon',
      groupset: 'Shimano Ultegra Di2 R8100',
      wheelset: 'DT Swiss ARC 1600 Disc',
      brakeType: 'Hydraulic Disc',
      cassette: '12-speed 11-30t',
      image: 'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=800',
      isVerified: true,
      sellerName: 'Sebastian Kraft',
      sellerAvatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200',
      location: 'Berlin, DE',
      report: {
        frameIntegrity: 'Pass',
        drivetrain: 'Pristine',
        wheelset: 'True & Sharp',
        safetyCheck: 'Verified'
      },
      description: 'The definitive time-trial and triathlon weapon. Integrated hydro system and bento box.'
    },
    date: 'June 06, 2026',
    status: 'Final Inspection',
    shippingAddress: {
      name: 'John Fletcher',
      street: '42 Richmond Terrace',
      city: 'London SW1A 2LL',
      zip: 'SW1A 2LL'
    },
    paymentSummary: {
      subtotal: 7850,
      protectionFee: 150,
      shipping: 200,
      tax: 785,
      total: 8985
    }
  }
];

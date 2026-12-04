// Exact Steam-like JSON structure matching your database records
export const SAMPLE_GAMES = [
  {
    name: 'Counter-Strike',
    type: 'game',
    genres: [{ id: '1', description: 'Action' }],
    is_free: false,
    ratings: {
      usk: { rating: '16' },
      dejus: {
        banned: '0',
        rating: '14',
        descriptors: 'Violência',
        required_age: '14',
        use_age_gate: '0',
        rating_generated: '1',
      },
      steam_germany: {
        banned: '0',
        rating: '16',
        descriptors: 'Drastische Gewalt',
        required_age: '16',
        use_age_gate: '0',
        rating_generated: '1',
      },
    },
    website: null,
    packages: [574941, 7],
    platforms: { mac: true, linux: true, windows: true },
    background: 'https://store.akamai.steamstatic.com/images/storepagebackground/app/10?t=1745368572',
    categories: [
      { id: 1, description: 'Multi-player' },
      { id: 49, description: 'PvP' },
      { id: 36, description: 'Online PvP' },
      { id: 37, description: 'Shared/Split Screen PvP' },
      { id: 66, description: 'Color Alternatives' },
      { id: 68, description: 'Custom Volume Controls' },
      { id: 75, description: 'Keyboard Only Option' },
      { id: 69, description: 'Stereo Sound' },
      { id: 8, description: 'Valve Anti-Cheat enabled' },
      { id: 62, description: 'Family Sharing' },
    ],
    developers: ['Valve'],
    metacritic: {
      url: 'https://www.metacritic.com/game/pc/counter-strike?ftag=MCD-06-10aaa1f',
      score: 88,
    },
    publishers: ['Valve'],
    screenshots: [
      {
        id: 0,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000132.1920x1080.jpg?t=1745368572',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000132.600x338.jpg?t=1745368572',
      },
      {
        id: 1,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000133.1920x1080.jpg?t=1745368572',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000133.600x338.jpg?t=1745368572',
      },
      {
        id: 2,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000134.1920x1080.jpg?t=1745368572',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000134.600x338.jpg?t=1745368572',
      },
      {
        id: 3,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000135.1920x1080.jpg?t=1745368572',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/0000000135.600x338.jpg?t=1745368572',
      },
    ],
    steam_appid: 10,
    header_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/header.jpg?t=1745368572',
    release_date: { date: '1 Nov, 2000', coming_soon: false },
    required_age: 0,
    support_info: { url: 'http://steamcommunity.com/app/10', email: '' },
    capsule_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/capsule_231x87.jpg?t=1745368572',
    about_the_game:
      "Play the world's number 1 online action game. Engage in an incredibly realistic brand of terrorist warfare in this wildly popular team-based game. Ally with teammates to complete strategic missions. Take out enemy sites. Rescue hostages. Your role affects your team's success. Your team's success affects your role.",
    background_raw:
      'https://store.akamai.steamstatic.com/images/storepagebackground/app/10?t=1745368572',
    package_groups: [
      {
        name: 'default',
        title: 'Buy Counter-Strike',
        selection_text: 'Select a purchase option',
        subs: [
          {
            packageid: 574941,
            option_text: 'Counter-Strike - Commercial License - ₹ 349',
            is_free_license: false,
            percent_savings: 0,
            price_in_cents_with_discount: 34900,
          },
          {
            packageid: 7,
            option_text: 'Counter-Strike: Condition Zero - ₹ 509',
            is_free_license: false,
            percent_savings: 0,
            price_in_cents_with_discount: 50900,
          },
        ],
      },
    ],
    price_overview: {
      final: 50900,
      initial: 50900,
      currency: 'INR',
      final_formatted: '₹ 509',
      discount_percent: 0,
      initial_formatted: '',
    },
    capsule_imagev5:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/10/capsule_184x69.jpg?t=1745368572',
    pc_requirements: {
      minimum:
        '\n\t\t\t<p><strong>Minimum:</strong> 500 mhz processor, 96mb ram, 16mb video card, Windows XP, Mouse, Keyboard, Internet Connection<br /></p>\n\t\t\t<p><strong>Recommended:</strong> 800 mhz processor, 128mb ram, 32mb+ video card, Windows XP, Mouse, Keyboard, Internet Connection<br /></p>\n\t\t\t',
      recommended:
        '\n\t\t\t<p><strong>Minimum:</strong> 500 mhz processor, 96mb ram, 16mb video card, Windows XP, Mouse, Keyboard, Internet Connection<br /></p>\n\t\t\t<p><strong>Recommended:</strong> 800 mhz processor, 128mb ram, 32mb+ video card, Windows XP, Mouse, Keyboard, Internet Connection<br /></p>\n\t\t\t',
    },
    recommendations: { total: 170690 },
    mac_requirements: {
      minimum:
        'Minimum: OS X  Snow Leopard 10.6.3, 1GB RAM, 4GB Hard Drive Space,NVIDIA GeForce 8 or higher, ATI X1600 or higher, or Intel HD 3000 or higher Mouse, Keyboard, Internet Connection',
    },
    short_description:
      "Play the world's number 1 online action game. Engage in an incredibly realistic brand of terrorist warfare in this wildly popular team-based game. Ally with teammates to complete strategic missions. Take out enemy sites. Rescue hostages. Your role affects your team's success. Your team's success affects your role.",
    linux_requirements: {
      minimum:
        'Minimum: Linux Ubuntu 12.04, Dual-core from Intel or AMD at 2.8 GHz, 1GB Memory, nVidia GeForce 8600/9600GT, ATI/AMD Radeaon HD2600/3600 (Graphic Drivers: nVidia 310, AMD 12.11), OpenGL 2.1, 4GB Hard Drive Space, OpenAL Compatible Sound Card',
    },
    content_descriptors: { ids: [2, 5], notes: 'Includes intense violence and blood.' },
    supported_languages:
      'English<strong>*</strong>, French<strong>*</strong>, German<strong>*</strong>, Italian<strong>*</strong>, Spanish - Spain<strong>*</strong>, Simplified Chinese<strong>*</strong>, Traditional Chinese<strong>*</strong>, Korean<strong>*</strong><br><strong>*</strong>languages with full audio support',
    detailed_description:
      "Play the world's number 1 online action game. Engage in an incredibly realistic brand of terrorist warfare in this wildly popular team-based game. Ally with teammates to complete strategic missions. Take out enemy sites. Rescue hostages. Your role affects your team's success. Your team's success affects your role.",
  },
  {
    name: 'Portal 2',
    type: 'game',
    genres: [
      { id: '1', description: 'Action' },
      { id: '4', description: 'Adventure' },
    ],
    is_free: false,
    ratings: {
      usk: { rating: '12' },
      dejus: {
        banned: '0',
        rating: '10',
        descriptors: 'Violência',
        required_age: '10',
        use_age_gate: '0',
        rating_generated: '1',
      },
    },
    website: 'http://www.thinkwithportals.com/',
    packages: [7877, 7878],
    platforms: { mac: true, linux: true, windows: true },
    background: 'https://store.akamai.steamstatic.com/images/storepagebackground/app/620?t=1728408614',
    categories: [
      { id: 2, description: 'Single-player' },
      { id: 1, description: 'Multi-player' },
      { id: 9, description: 'Co-op' },
      { id: 38, description: 'Online Co-op' },
      { id: 13, description: 'Captions available' },
      { id: 30, description: 'Steam Workshop' },
      { id: 18, description: 'Partial Controller Support' },
    ],
    developers: ['Valve'],
    metacritic: {
      url: 'https://www.metacritic.com/game/pc/portal-2?ftag=MCD-06-10aaa1f',
      score: 95,
    },
    publishers: ['Valve'],
    screenshots: [
      {
        id: 0,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/0000004400.1920x1080.jpg?t=1728408614',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/0000004400.600x338.jpg?t=1728408614',
      },
      {
        id: 1,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/0000004401.1920x1080.jpg?t=1728408614',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/0000004401.600x338.jpg?t=1728408614',
      },
    ],
    steam_appid: 620,
    header_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/header.jpg?t=1728408614',
    release_date: { date: '18 Apr, 2011', coming_soon: false },
    required_age: 0,
    support_info: { url: 'https://help.steampowered.com/', email: '' },
    capsule_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/capsule_231x87.jpg?t=1728408614',
    background_raw:
      'https://store.akamai.steamstatic.com/images/storepagebackground/app/620?t=1728408614',
    package_groups: [
      {
        name: 'default',
        title: 'Buy Portal 2',
        subs: [
          {
            packageid: 7877,
            option_text: 'Portal 2 - ₹ 479',
            is_free_license: false,
            percent_savings: 0,
            price_in_cents_with_discount: 47900,
          },
        ],
      },
    ],
    price_overview: {
      final: 47900,
      initial: 47900,
      currency: 'INR',
      final_formatted: '₹ 479',
      discount_percent: 0,
      initial_formatted: '',
    },
    pc_requirements: {
      minimum:
        '<p><strong>Minimum:</strong></p><ul><li><strong>OS:</strong> Windows 7 / Vista / XP</li><li><strong>Processor:</strong> 3.0 GHz P4, Dual Core 2.0 (or higher) or AMD64X2 (or higher)</li><li><strong>Memory:</strong> 2 GB RAM</li><li><strong>Graphics:</strong> Video card must be 128 MB or more and should be a DirectX 9-compatible with support for Pixel Shader 2.0b (ATI Radeon X800 or higher / NVIDIA GeForce 7600 or higher / Intel HD Graphics 2000 or higher).</li><li><strong>Hard Drive:</strong> 8 GB available space</li></ul>',
      recommended:
        '<p><strong>Recommended:</strong></p><ul><li><strong>OS:</strong> Windows 7 / Vista / XP</li><li><strong>Processor:</strong> Dual core from Intel or AMD at 2.8 GHz</li><li><strong>Memory:</strong> 4 GB RAM</li><li><strong>Graphics:</strong> nVidia GeForce 7900 GTX or higher / ATI Radeon X1900 or higher / Intel HD Graphics 5000 or higher</li><li><strong>Hard Drive:</strong> 8 GB available space</li></ul>',
    },
    recommendations: { total: 425100 },
    mac_requirements: {
      minimum:
        'Minimum: OS X 10.6.7 or later, 2GB RAM, 8GB Hard Drive Space, ATI Radeon X1600 or higher / NVIDIA GeForce 7600 or higher / Intel HD Graphics 3000 or higher.',
    },
    short_description:
      "The 'Perpetual Testing Initiative' has been expanded to allow you to design co-op puzzles for you and your friends!",
    linux_requirements: {
      minimum:
        'Minimum: Ubuntu 12.04, Dual core from Intel or AMD at 2.8 GHz, 4GB RAM, nVidia GeForce 8600/9600GT, ATI/AMD Radeon HD2600/3600, OpenGL 2.1, 8GB Hard Drive Space.',
    },
    content_descriptors: { ids: [], notes: null },
    supported_languages:
      'English<strong>*</strong>, French<strong>*</strong>, German<strong>*</strong>, Russian<strong>*</strong>, Spanish - Spain<strong>*</strong>',
    detailed_description:
      'Portal 2 draws from the award-winning formula of innovative gameplay, story, and music that earned the original Portal over 70 industry accolades.',
  },
  {
    name: 'Team Fortress 2',
    type: 'game',
    genres: [{ id: '1', description: 'Action' }],
    is_free: true,
    ratings: {
      usk: { rating: '16' },
      dejus: {
        banned: '0',
        rating: '14',
        descriptors: 'Violência',
        required_age: '14',
        use_age_gate: '0',
        rating_generated: '1',
      },
    },
    website: 'http://www.tf2.com/',
    packages: [420],
    platforms: { mac: false, linux: true, windows: true },
    background: 'https://store.akamai.steamstatic.com/images/storepagebackground/app/440?t=1726528340',
    categories: [
      { id: 1, description: 'Multi-player' },
      { id: 49, description: 'PvP' },
      { id: 36, description: 'Online PvP' },
      { id: 8, description: 'Valve Anti-Cheat enabled' },
      { id: 30, description: 'Steam Workshop' },
    ],
    developers: ['Valve'],
    metacritic: {
      url: 'https://www.metacritic.com/game/pc/team-fortress-2?ftag=MCD-06-10aaa1f',
      score: 92,
    },
    publishers: ['Valve'],
    screenshots: [
      {
        id: 0,
        path_full:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/440/0000002153.1920x1080.jpg?t=1726528340',
        path_thumbnail:
          'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/440/0000002153.600x338.jpg?t=1726528340',
      },
    ],
    steam_appid: 440,
    header_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/440/header.jpg?t=1726528340',
    release_date: { date: '10 Oct, 2007', coming_soon: false },
    required_age: 0,
    support_info: { url: 'http://steamcommunity.com/app/440', email: '' },
    capsule_image:
      'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/440/capsule_231x87.jpg?t=1726528340',
    background_raw:
      'https://store.akamai.steamstatic.com/images/storepagebackground/app/440?t=1726528340',
    package_groups: [],
    price_overview: null,
    pc_requirements: {
      minimum:
        '<p><strong>Minimum:</strong></p><ul><li><strong>OS:</strong> Windows 7/8/8.1/10 (32/64-bit)</li><li><strong>Processor:</strong> 1.7 GHz Processor or better</li><li><strong>Memory:</strong> 512 MB RAM</li><li><strong>Graphics:</strong> DirectX 8.1 level Graphics Card (Requires support for SSE)</li><li><strong>Hard Drive:</strong> 15 GB available space</li></ul>',
      recommended:
        '<p><strong>Recommended:</strong></p><ul><li><strong>OS:</strong> Windows 7/8/8.1/10 (32/64-bit)</li><li><strong>Processor:</strong> Pentium 4 processor (3.0GHz, or better)</li><li><strong>Memory:</strong> 1 GB RAM</li><li><strong>Graphics:</strong> DirectX 9 level Graphics Card</li><li><strong>Hard Drive:</strong> 15 GB available space</li></ul>',
    },
    recommendations: { total: 1024890 },
    mac_requirements: { minimum: 'Minimum: OS X 10.6.4 or later, 1GB RAM, 15GB Hard Drive Space' },
    short_description:
      'Nine distinct classes provide a broad range of tactical abilities and personalities. Constantly updated with new game modes, maps, equipment and more!',
    linux_requirements: {
      minimum:
        'Minimum: Ubuntu 12.04, Dual core from Intel or AMD at 2.8 GHz, 1GB RAM, nVidia GeForce 8600/9600GT, ATI/AMD Radeon HD2600/3600, OpenGL 2.1, 15GB Hard Drive Space.',
    },
    content_descriptors: { ids: [2, 5], notes: 'Cartoon violence' },
    supported_languages:
      'English<strong>*</strong>, German<strong>*</strong>, French<strong>*</strong>, Spanish - Spain<strong>*</strong>',
    detailed_description:
      'One of the most popular free online action games of all time—Team Fortress 2 delivers frequent updates that include new game modes, maps, equipment and more.',
  },
];

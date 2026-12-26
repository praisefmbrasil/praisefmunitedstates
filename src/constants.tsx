
import { Program } from './types'

export const COLORS = {
  ACCENT: '#ff6600',
  DARK: '#1a1a1a',
  GRAY: '#f3f4f6'
}

const IMAGES = {
  DANIEL_BROOKS: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1783132371/daniel-brooks_qbfdgc.webp',
  RACHAEL_HARRIS: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1782158974/rachael-harris_pwfg0z.webp',
  MICHAEL_RAY: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1783132371/michael-ray_n6ylzs.webp',
  STANCY_CAMPBELL: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1782157748/stancy-campbell_zwsout.webp',
  NICK_CUSACK: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1792222383/weekend-morning_f0j3oi.webp',
  SUNDAY_SERVICE: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1781538248/sunday-service_xmj94r.webp',
  FIRST_PLAY: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1797167813/madison_blake_soorfb.webp',
  LEXXA: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1791853506/praise-fm-rock_mz54t4.webp',
  AVA_BROOKS: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1782158973/ava-brooks_oyzibl.webp',
  ANTHEMS: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1797171306/praise-fm-anthems_ldhey3.webp',
  KENNY_AJ: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1791853506/praise-fm-flow_ef6gqq.webp',
  SARAH_JORDAN: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1782158974/sarah-jordan_tfnxpp.webp',
  WORSHIP: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1797192764/worship_g5bahm.webp',
  CHILL_MIX: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1785297426/chill-mix_btpsnv.webp',
  CLUB_MIX: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1785297861/club-mix_ritmbx.webp',
  BLACK_SOUL: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1786538567/praisefmblacksoul_hvo3ah.webp',
  INTRODUCING_DANCE: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1798173954/introducing_dance_xifg5d.webp',
  BLACK_SOUL_MIX: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1798173954/black_soul_mix_kgkyl0.webp',
  COUNTRY: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1791176495/praise-fm-country_wi9hll.webp',
  ROCK_MIX: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1791176390/praise-fm-rock-mix_fstjt3.webp',
  NON_STOP: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1791176390/non-stop_frjo6q.webp',
  WORKOUT: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1796175521/praise-fm-workout_lmctmc.webp',
  ETHAN_MCRAE: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1796184460/introducing_trsd36.webp',
  BETTHA_LAINE: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1796184491/dj-bettha_laine_pshbl1.webp',
  SPORTS_HIGHLIGHTS: 'https://res.cloudinary.com/dtecypmsh/image/upload/v1794110192/praise-fm-sports_bpddb7.webp',
}

const anthems: Program = {
  id: 'praise-fm-anthems',
  title: 'Praise FM Anthems',
  host: '',
  startTime: '21:00',
  endTime: '22:00',
  description: 'An hour of Christian hits and worship favorites you can sing along to.',
  image: IMAGES.ANTHEMS
}

const weekday: Program[] = [
  {
    id: 'midnight-grace',
    title: 'Midnight Grace',
    host: 'Daniel Brooks',
    startTime: '00:00',
    endTime: '06:00',
    description: 'Overnight worship.',
    image: IMAGES.DANIEL_BROOKS
  },
  {
    id: 'praise-fm-workout-morning',
    title: 'Praise FM Workout',
    host: '',
    startTime: '06:00',
    endTime: '07:00',
    description: 'Fuel your faith and power your workout with nonstop high-energy Christian music.',
    image: IMAGES.WORKOUT
  },
  {
    id: 'Morning Show',
    title: 'Breakfast',
    host: 'Stancy Campbell',
    startTime: '07:00',
    endTime: '12:00',
    description: 'Music, encouragement and inspiration.',
    image: IMAGES.STANCY_CAMPBELL
  },
  {
    id: 'introducing-weekday',
    title: 'Introducing',
    host: 'Ethan McRae',
    startTime: '12:00',
    endTime: '13:00',
    description: 'Discover Christian EDM, fresh electronic beats, inspiring remixes and emerging artists.',
    image: IMAGES.ETHAN_MCRAE
  },
  {
    id: 'sports-highlights',
    title: 'Praise FM Sports Highlights',
    host: 'Praise FM',
    startTime: '13:00',
    endTime: '14:00',
    description: 'The top sports stories and highlights from last night.',
    image: IMAGES.SPORTS_HIGHLIGHTS
  },
  {
    id: 'midday-grace',
    title: 'Midday Grace',
    host: 'Michael Ray',
    startTime: '14:00',
    endTime: '16:00',
    description: 'Faith and encouragement through music.',
    image: IMAGES.MICHAEL_RAY
  },
  {
    id: 'praise-fm-flow',
    title: 'Praise FM Flow',
    host: 'DJ Kenny AJ',
    startTime: '16:00',
    endTime: '17:00',
    description: 'Hip Hop and energy.',
    image: IMAGES.KENNY_AJ
  },
  {
    id: 'carpool',
    title: 'Praise FM Carpool',
    host: 'Rachel Harris',
    startTime: '17:00',
    endTime: '18:00',
    description: 'Your company on the way home.',
    image: IMAGES.RACHAEL_HARRIS
  },
  {
    id: 'praise-fm-workout-evening',
    title: 'Praise FM Workout',
    host: '',
    startTime: '18:00',
    endTime: '19:00',
    description: 'Fuel your faith and power your workout with nonstop high-energy Christian music.',
    image: IMAGES.WORKOUT
  },
  {
    id: 'future-artists',
    title: 'Praise FM Future Artists',
    host: 'Sarah Jordan',
    startTime: '19:00',
    endTime: '20:00',
    description: 'Discover the future sound of Christian music.',
    image: IMAGES.SARAH_JORDAN
  },
  {
    id: 'praise-fm-rock',
    title: 'Praise FM Rock',
    host: 'Lexxa',
    startTime: '20:00',
    endTime: '21:00',
    description: 'Christian rock and Faith.',
    image: IMAGES.LEXXA
  },
  anthems,
  {
    id: 'praise-fm-chill',
    title: 'Praise FM Chill',
    host: 'Ava Brooks',
    startTime: '22:00',
    endTime: '00:00',
    description: 'Ava Brooks brings the best of the Chill',
    image: IMAGES.AVA_BROOKS
  }
]

// Grade específica de Sábado (Saturday)
const saturday: Program[] = [
  {
    id: 'saturday-introducing-dance',
    title: 'Introducing Dance',
    host: 'Liam Sanders',
    startTime: '00:00',
    endTime: '02:00',
    description: 'Liam Sanders introduces new artists and fresh tracks from the Christian dance scene.',
    image: IMAGES.INTRODUCING_DANCE
  },
  {
    id: 'saturday-overnight-rock-mix',
    title: 'Praise FM Rock Mix',
    host: 'Praise FM',
    startTime: '02:00',
    endTime: '04:00',
    description: 'Two hours of Christian rock, from alternative tracks to heavy riffs.',
    image: IMAGES.ROCK_MIX
  },
  {
    id: 'saturday-black-soul-mix',
    title: 'Praise FM Black Soul Mix',
    host: 'Praise FM',
    startTime: '04:00',
    endTime: '06:00',
    description: 'A late-night blend of contemporary gospel, soul and R&B.',
    image: IMAGES.BLACK_SOUL_MIX
  },
  {
    id: 'saturday-praise-fm-workout',
    title: 'Praise FM Workout',
    host: '',
    startTime: '06:00',
    endTime: '07:00',
    description: 'Fuel your faith and power your workout with nonstop high-energy Christian music.',
    image: IMAGES.WORKOUT
  },
  {
    id: 'saturday-weekend-morning',
    title: 'Weekend Morning',
    host: 'Nick Cusack',
    startTime: '07:00',
    endTime: '12:00',
    description: 'A fresh weekend morning with music, faith and inspiration.',
    image: IMAGES.NICK_CUSACK
  },
  {
    id: 'saturday-sports-highlights',
    title: 'Praise FM Sports Highlights',
    host: 'Praise FM',
    startTime: '12:00',
    endTime: '13:00',
    description: 'The top sports stories and highlights from last night.',
    image: IMAGES.SPORTS_HIGHLIGHTS
  },
  {
    id: 'saturday-introducing',
    title: 'Introducing',
    host: 'Bettha Laine',
    startTime: '13:00',
    endTime: '14:00',
    description: 'Discover Christian EDM, fresh electronic beats, inspiring remixes and emerging artists.',
    image: IMAGES.BETTHA_LAINE
  },
  {
    id: 'saturday-midday-grace',
    title: 'Midday Grace',
    host: 'Michael Ray',
    startTime: '14:00',
    endTime: '16:00',
    description: 'Faith and encouragement through music.',
    image: IMAGES.MICHAEL_RAY
  },
  {
    id: 'maia-millers-club-mix',
    title: "Maia Miller's Club Mix",
    host: 'DJ Maia Miller',
    startTime: '16:00',
    endTime: '17:00',
    description: 'Kick off your Saturday with high-energy Christian music.',
    image: IMAGES.CLUB_MIX
  },
  {
    id: 'praise-fm-black-soul',
    title: 'Praise FM Black Soul',
    host: 'Jeff Olumbe',
    startTime: '17:00',
    endTime: '18:00',
    description: 'Celebrating Black gospel and soul music.',
    image: IMAGES.BLACK_SOUL
  },
  {
    id: 'saturday-praise-fm-country',
    title: 'Praise FM Country',
    host: 'Luke Dawson',
    startTime: '18:00',
    endTime: '19:00',
    description: 'Country gospel and songs of faith.',
    image: IMAGES.COUNTRY
  },
  {
    id: 'saturday-praise-fm-rock-mix',
    title: 'Praise FM Rock Mix',
    host: 'Praise FM',
    startTime: '19:00',
    endTime: '20:00',
    description: 'A nonstop mix of Christian rock.',
    image: IMAGES.ROCK_MIX
  },
  {
    ...anthems,
    startTime: '20:00',
    endTime: '21:00'
  },
  {
    id: 'saturday-praise-fm-non-stop',
    title: 'Praise FM Non Stop',
    host: 'Praise FM',
    startTime: '21:00',
    endTime: '22:00',
    description: 'One hour of nonstop Christian music.',
    image: IMAGES.NON_STOP
  },
  {
    id: 'saturday-praise-fm-chill-mix',
    title: 'Praise FM Chill Mix',
    host: 'Praise FM',
    startTime: '22:00',
    endTime: '00:00',
    description: 'A smooth two-hour mix to close out Saturday.',
    image: IMAGES.CHILL_MIX
  }
]

const sunday: Program[] = [
  {
    id: 'sunday-introducing-dance',
    title: 'Introducing Dance',
    host: 'Liam Sanders',
    startTime: '00:00',
    endTime: '02:00',
    description: 'Liam Sanders introduces new artists and fresh tracks from the Christian dance scene.',
    image: IMAGES.INTRODUCING_DANCE
  },
  {
    id: 'sunday-overnight-rock-mix',
    title: 'Praise FM Rock Mix',
    host: 'Praise FM',
    startTime: '02:00',
    endTime: '04:00',
    description: 'Two hours of Christian rock, from alternative tracks to heavy riffs.',
    image: IMAGES.ROCK_MIX
  },
  {
    id: 'sunday-black-soul-mix',
    title: 'Praise FM Black Soul Mix',
    host: 'Praise FM',
    startTime: '04:00',
    endTime: '06:00',
    description: 'A late-night blend of contemporary gospel, soul and R&B.',
    image: IMAGES.BLACK_SOUL_MIX
  },
  {
    id: 'sunday-praise-fm-workout',
    title: 'Praise FM Workout',
    host: '',
    startTime: '06:00',
    endTime: '07:00',
    description: 'Fuel your faith and power your workout with nonstop high-energy Christian music.',
    image: IMAGES.WORKOUT
  },
  {
    id: 'sunday-weekend-morning',
    title: 'Weekend Morning',
    host: 'Nick Cusack',
    startTime: '07:00',
    endTime: '12:00',
    description: 'A fresh weekend morning with music, faith and inspiration.',
    image: IMAGES.NICK_CUSACK
  },
  {
    id: 'sunday-sports-highlights',
    title: 'Praise FM Sports Highlights',
    host: 'Praise FM',
    startTime: '12:00',
    endTime: '13:00',
    description: 'The top sports stories and highlights from last night.',
    image: IMAGES.SPORTS_HIGHLIGHTS
  },
  {
    id: 'sunday-introducing',
    title: 'Introducing',
    host: 'Bettha Laine',
    startTime: '13:00',
    endTime: '14:00',
    description: 'Discover Christian EDM, fresh electronic beats, inspiring remixes and emerging artists.',
    image: IMAGES.BETTHA_LAINE
  },
  {
    id: 'sunday-midday-grace',
    title: 'Midday Grace',
    host: 'Michael Ray',
    startTime: '14:00',
    endTime: '16:00',
    description: 'Faith and encouragement through music.',
    image: IMAGES.MICHAEL_RAY
  },
  {
    id: 'sunday-praise-fm-country',
    title: 'Praise FM Country',
    host: 'Luke Dawson',
    startTime: '16:00',
    endTime: '17:00',
    description: 'Country gospel and songs of faith.',
    image: IMAGES.COUNTRY
  },
  {
    id: 'sunday-praise-fm-non-stop',
    title: 'Praise FM Non Stop',
    host: 'Praise FM',
    startTime: '17:00',
    endTime: '18:00',
    description: 'One hour of nonstop Christian music.',
    image: IMAGES.NON_STOP
  },
  {
    id: 'sunday-worship-evening',
    title: 'Worship',
    host: 'Praise FM',
    startTime: '18:00',
    endTime: '19:00',
    description: 'Evening worship and peaceful Christian music.',
    image: IMAGES.WORSHIP
  },
  {
    id: 'first-play',
    title: 'Praise FM First Play',
    host: 'Madison Blake',
    startTime: '19:00',
    endTime: '20:00',
    description: 'Madison Blake brings you the latest releases from your favorite Christian artists.',
    image: IMAGES.FIRST_PLAY
  },
  {
    id: 'sunday-service',
    title: 'Sunday Service',
    host: 'Guest',
    startTime: '20:00',
    endTime: '21:00',
    description: 'A message of faith, hope and encouragement.',
    image: IMAGES.SUNDAY_SERVICE
  },
  anthems,
  {
    id: 'sunday-praise-fm-chill-mix',
    title: 'Praise FM Chill Mix',
    host: 'Praise FM',
    startTime: '22:00',
    endTime: '00:00',
    description: 'A smooth mix to close out Sunday.',
    image: IMAGES.CHILL_MIX
  }
]

export const SCHEDULES: Record<number, Program[]> = {
  0: sunday,    // Domingo: Workout 06h, Sports 12h, Introducing 13h, Worship 18h
  1: weekday,   // Segunda: Workout 06h e 18h, Introducing 12h, Sports 13h, Carpool 17h
  2: weekday,   // Terça
  3: weekday,   // Quarta
  4: weekday,   // Quinta
  5: weekday,   // Sexta
  6: saturday   // Sábado: Workout 06h, Sports 12h, Introducing 13h
}



